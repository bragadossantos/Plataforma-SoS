package ao.sos.hub.service;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.infra.InicializacaoListener;
import ao.sos.hub.infra.ValidadorWar;
import ao.sos.hub.infra.ValidadorWar.Relatorio;
import ao.sos.hub.model.ItemValidacao;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Submissão de sistemas e de novas versões (RF20, RF21, RF24, RF13). */
public class SubmissaoService {

    /** Um ficheiro recebido do formulário. */
    public record Upload(String nome, long tamanho, InputStream conteudo) {
    }

    public record Pedido(String slug, String nome, String descricao, String categoria, String tipo,
            String urlExterna, String demoCredenciais, String autores) {
    }

    public record Resultado(long sistemaId, boolean aprovado) {
    }

    private static final long MAX_SQL = 2L * 1024 * 1024;
    private static final Set<String> ESTADOS_SEM_ACTIVAR = Set.of("SUBMETIDA", "REJEITADA", "FALHOU", "VALIDADA");

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();

    /** Regista um sistema novo (interno com .war, ou externo só com URL) e valida o .war. */
    public Resultado submeter(UserDTO autor, Pedido p, Upload war, Upload sql) {
        validarCampos(p);
        boolean externo = "EXTERNO".equals(p.tipo());
        if (!externo && (war == null || war.tamanho() == 0)) {
            throw new ErroNegocio("Escolhe o ficheiro .war do sistema.");
        }
        if (sistemas.slugExiste(p.slug())) {
            throw new ErroNegocio("O identificador \"" + p.slug() + "\" já está a ser usado.");
        }

        long sistemaId;
        try {
            sistemaId = sistemas.criar(p.slug(), p.nome().trim(), p.descricao().trim(), categoria(p.categoria()),
                    externo ? "EXTERNO" : "INTERNO", externo ? p.urlExterna().trim() : null,
                    vazioParaNulo(p.demoCredenciais()), p.autores().trim(), autor.getId());
        } catch (ErroPlataforma e) {
            if (Db.eDuplicado(e)) {
                throw new ErroNegocio("O identificador \"" + p.slug() + "\" já está a ser usado.");
            }
            throw e;
        }

        if (externo) {
            sistemas.definirEstado(sistemaId, "VALIDADA", null);
            return new Resultado(sistemaId, true);
        }
        boolean aprovado = guardarEValidar(sistemaId, p.slug(), 1, war, sql, null);
        actualizarEstadoDoSistema(sistemaId, aprovado);
        return new Resultado(sistemaId, aprovado);
    }

    /** Submete uma nova versão de um sistema interno já existente. */
    public Resultado novaVersao(UserDTO autor, boolean podeGerirTodos, Sistema s, Upload war, Upload sql, String notas) {
        if (!podeGerirTodos && s.getAutorId() != autor.getId()) {
            throw new ErroNegocio("Só o autor do sistema pode submeter uma nova versão.");
        }
        if (s.isExterno()) {
            throw new ErroNegocio("Sistemas externos não têm .war.");
        }
        if ("REMOVIDA".equals(s.getEstado())) {
            throw new ErroNegocio("Este sistema foi removido.");
        }
        if (war == null || war.tamanho() == 0) {
            throw new ErroNegocio("Escolhe o ficheiro .war da nova versão.");
        }
        int numero = versoes.proximoNumero(s.getId());
        boolean aprovado = guardarEValidar(s.getId(), s.getSlug(), numero, war, sql, vazioParaNulo(notas));
        // Se o sistema já está no ar, a nova versão fica à espera de aprovação sem mexer no estado dele.
        if (ESTADOS_SEM_ACTIVAR.contains(s.getEstado())) {
            actualizarEstadoDoSistema(s.getId(), aprovado);
        }
        return new Resultado(s.getId(), aprovado);
    }

    private void actualizarEstadoDoSistema(long sistemaId, boolean aprovado) {
        if (aprovado) {
            sistemas.definirEstado(sistemaId, "VALIDADA", null);
        } else {
            String motivo = versoes.doSistema(sistemaId).stream().findFirst()
                    .flatMap(v -> v.getRelatorio().stream().filter(i -> i.getNivel() == ItemValidacao.Nivel.ERRO).findFirst())
                    .map(i -> i.getCodigo() + ": " + i.getDetalhe()).orElse("A validação falhou.");
            sistemas.definirEstado(sistemaId, "REJEITADA", motivo.length() > 500 ? motivo.substring(0, 500) : motivo);
        }
    }

    private boolean guardarEValidar(long sistemaId, String slug, int numero, Upload war, Upload sql, String notas) {
        Path pasta = InicializacaoListener.pastaUploads().resolve(slug);
        Path temporario = pasta.resolve("tmp-" + UUID.randomUUID() + ".war");
        try {
            Files.createDirectories(pasta);
            String sha256 = copiar(war, temporario, ValidadorWar.MAX_BYTES, "O .war tem mais de 50 MB.");
            Path definitivo = pasta.resolve("v" + numero + "-" + sha256.substring(0, 8) + ".war");
            Files.move(temporario, definitivo, StandardCopyOption.REPLACE_EXISTING);

            String scriptGuardado = null;
            if (sql != null && sql.tamanho() > 0) {
                Path destino = pasta.resolve("v" + numero + "-script.sql");
                copiar(sql, destino, MAX_SQL, "O script .sql tem mais de 2 MB.");
                scriptGuardado = destino.toString();
            }

            Relatorio relatorio = ValidadorWar.validar(definitivo, slug);
            String texto = relatorio.itens().stream().map(ItemValidacao::serializar).collect(Collectors.joining("\n"));
            versoes.criar(sistemaId, numero, definitivo.toString(), Files.size(definitivo), sha256, notas,
                    relatorio.aprovado() ? "VALIDADA" : "REJEITADA", texto, scriptGuardado);
            return relatorio.aprovado();
        } catch (IOException e) {
            throw new ErroPlataforma("Não foi possível guardar o ficheiro enviado.", e);
        } finally {
            try {
                Files.deleteIfExists(temporario);
            } catch (IOException ignorada) {
                // o ficheiro temporário fica na pasta de uploads; não afecta o resultado
            }
        }
    }

    /** Copia o upload para disco com limite de tamanho e devolve o SHA-256. */
    private String copiar(Upload upload, Path destino, long limite, String mensagemLimite) throws IOException {
        MessageDigest resumo;
        try {
            resumo = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        long total = 0;
        byte[] bloco = new byte[8192];
        try (InputStream in = upload.conteudo(); OutputStream out = Files.newOutputStream(destino)) {
            int lidos;
            while ((lidos = in.read(bloco)) != -1) {
                total += lidos;
                if (total > limite) {
                    throw new ErroNegocio(mensagemLimite);
                }
                resumo.update(bloco, 0, lidos);
                out.write(bloco, 0, lidos);
            }
        }
        return HexFormat.of().formatHex(resumo.digest());
    }

    private void validarCampos(Pedido p) {
        String erroSlug = ValidadorWar.erroDoSlug(p.slug());
        if (erroSlug != null) {
            throw new ErroNegocio(erroSlug);
        }
        if (p.nome() == null || p.nome().trim().length() < 3 || p.nome().trim().length() > 120) {
            throw new ErroNegocio("O nome do sistema deve ter 3 a 120 caracteres.");
        }
        if (p.descricao() == null || p.descricao().trim().length() < 10 || p.descricao().trim().length() > 2000) {
            throw new ErroNegocio("A descrição deve ter 10 a 2000 caracteres.");
        }
        if (p.autores() == null || p.autores().trim().isEmpty() || p.autores().length() > 300) {
            throw new ErroNegocio("Indica os autores (até 300 caracteres).");
        }
        if (p.demoCredenciais() != null && p.demoCredenciais().length() > 300) {
            throw new ErroNegocio("As credenciais de demonstração têm mais de 300 caracteres.");
        }
        if ("EXTERNO".equals(p.tipo())) {
            try {
                URI uri = URI.create(p.urlExterna() == null ? "" : p.urlExterna().trim());
                if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null
                        || p.urlExterna().length() > 300) {
                    throw new ErroNegocio("O URL externo deve começar por http:// ou https://.");
                }
            } catch (IllegalArgumentException e) {
                throw new ErroNegocio("O URL externo não é válido.");
            }
        }
    }

    private static String categoria(String categoria) {
        String c = categoria == null ? "" : categoria.trim();
        return c.isEmpty() ? "Outros" : (c.length() > 60 ? c.substring(0, 60) : c);
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    /** Actualização de um processo: o autor (ou quem gere todos os sistemas) corrige os dados; o slug não muda. */
    public void actualizarDados(UserDTO quem, boolean podeGerirTodos, Sistema s, Pedido p) {
        if (!podeGerirTodos && s.getAutorId() != quem.getId()) {
            throw new ErroNegocio("Só o autor do sistema pode alterar os seus dados.");
        }
        if ("REMOVIDA".equals(s.getEstado())) {
            throw new ErroNegocio("Este sistema foi removido.");
        }
        validarCampos(new Pedido(s.getSlug(), p.nome(), p.descricao(), p.categoria(), s.getTipo(), p.urlExterna(),
                p.demoCredenciais(), p.autores()));
        sistemas.actualizarDados(s.getId(), p.nome().trim(), p.descricao().trim(), categoria(p.categoria()),
                s.isExterno() ? p.urlExterna().trim() : null, vazioParaNulo(p.demoCredenciais()), p.autores().trim());
    }
}
