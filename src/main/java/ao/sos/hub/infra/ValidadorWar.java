package ao.sos.hub.infra;

import ao.sos.hub.model.ItemValidacao;
import ao.sos.hub.model.ItemValidacao.Nivel;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/** Validação automática de um .war (V1 a V8 do REQUISITOS.md §6). Não executa nada do ficheiro: só o lê. */
public final class ValidadorWar {

    public static final long MAX_BYTES = 50L * 1024 * 1024;
    private static final long MAX_DESCOMPRIMIDO = 400L * 1024 * 1024;
    private static final long MAX_ENTRADA_LIDA = 5L * 1024 * 1024;
    private static final int JAVA_MAXIMO = 65; // major version do Java 21
    private static final Pattern SLUG = Pattern.compile("^[a-z][a-z0-9-]{2,30}$");
    private static final List<String> CHAVES_OBRIGATORIAS =
            List.of("sos.nome", "sos.slug", "sos.versao", "sos.autores", "sos.descricao");

    /** Caminhos da própria plataforma e do Tomcat: um sistema de colega não pode ocupá-los. */
    public static final Set<String> RESERVADOS = Set.of("manager", "host-manager", "api", "static", "admin", "docs",
            "examples", "root", "login", "logout", "registo", "painel", "sistemas", "autor", "conta", "health",
            "list", "new", "insert", "edit", "update", "delete", "users", "utilizadores");

    public record Relatorio(List<ItemValidacao> itens, Properties sos) {
        public boolean aprovado() {
            return itens.stream().noneMatch(i -> i.getNivel() == Nivel.ERRO);
        }
    }

    private ValidadorWar() {
    }

    public static boolean slugValido(String slug) {
        return slug != null && SLUG.matcher(slug).matches() && !RESERVADOS.contains(slug);
    }

    /** Devolve a mensagem de erro do slug, ou null se estiver bem. */
    public static String erroDoSlug(String slug) {
        if (slug == null || !SLUG.matcher(slug).matches()) {
            return "O identificador (slug) deve ter 3 a 31 caracteres: minúsculas, números e hífen, a começar por letra.";
        }
        if (RESERVADOS.contains(slug)) {
            return "O identificador \"" + slug + "\" está reservado pela plataforma ou pelo Tomcat.";
        }
        return null;
    }

    public static Relatorio validar(Path war, String slug) {
        List<ItemValidacao> itens = new ArrayList<>();
        Properties sos = new Properties();

        String erroSlug = erroDoSlug(slug);
        itens.add(erroSlug == null
                ? new ItemValidacao(Nivel.OK, "V6", "Identificador (slug)", "\"" + slug + "\" é válido e não está reservado.")
                : new ItemValidacao(Nivel.ERRO, "V6", "Identificador (slug)", erroSlug));

        try {
            long tamanho = Files.size(war);
            if (tamanho > MAX_BYTES) {
                itens.add(new ItemValidacao(Nivel.ERRO, "V1", "Ficheiro .war", "Tem mais de 50 MB."));
                return new Relatorio(itens, sos);
            }
            try (ZipFile zip = new ZipFile(war.toFile())) {
                itens.add(new ItemValidacao(Nivel.OK, "V1", "Ficheiro .war", "É um ZIP válido (" + zip.size() + " entradas)."));
                analisar(zip, slug, itens, sos);
            } catch (ZipException e) {
                itens.add(new ItemValidacao(Nivel.ERRO, "V1", "Ficheiro .war", "Não é um ZIP/WAR válido: " + e.getMessage()));
            }
        } catch (IOException e) {
            itens.add(new ItemValidacao(Nivel.ERRO, "V1", "Ficheiro .war", "Não foi possível ler o ficheiro."));
        }
        return new Relatorio(itens, sos);
    }

    private static void analisar(ZipFile zip, String slug, List<ItemValidacao> itens, Properties sos) throws IOException {
        boolean temWebInf = false;
        boolean entradaPerigosa = false;
        long totalDescomprimido = 0;
        int maiorMajor = 0;
        int classes = 0;
        List<String> usaJavax = new ArrayList<>();
        boolean taglibAntigo = false;
        boolean jdbcNoLib = false;
        boolean webXmlLegado = false;
        String contextXml = null;
        boolean temSosProperties = false;

        Enumeration<? extends ZipEntry> entradas = zip.entries();
        while (entradas.hasMoreElements()) {
            ZipEntry entrada = entradas.nextElement();
            String nome = entrada.getName();
            if (nome.contains("..") || nome.startsWith("/") || nome.contains("\\")) {
                entradaPerigosa = true;
            }
            if (entrada.getSize() > 0) {
                totalDescomprimido += entrada.getSize();
            }
            if (nome.startsWith("WEB-INF/")) {
                temWebInf = true;
            }
            String minusculas = nome.toLowerCase();
            if (minusculas.startsWith("web-inf/lib/") && (minusculas.contains("mysql-connector"))) {
                jdbcNoLib = true;
            }
            if (entrada.isDirectory() || entrada.getSize() > MAX_ENTRADA_LIDA) {
                continue;
            }
            if (nome.startsWith("WEB-INF/classes/") && nome.endsWith(".class")) {
                byte[] bytes = ler(zip, entrada);
                classes++;
                if (bytes.length > 8) {
                    maiorMajor = Math.max(maiorMajor, ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF));
                }
                if (new String(bytes, StandardCharsets.ISO_8859_1).contains("javax/servlet") && usaJavax.size() < 3) {
                    usaJavax.add(nome);
                }
            } else if (minusculas.endsWith(".jsp") || minusculas.endsWith(".jspf") || minusculas.endsWith(".tag")) {
                String texto = new String(ler(zip, entrada), StandardCharsets.UTF_8);
                if (texto.contains("javax.servlet") && usaJavax.size() < 3) {
                    usaJavax.add(nome);
                }
                if (texto.contains("java.sun.com/jsp/jstl")) {
                    taglibAntigo = true;
                }
            } else if (nome.equals("WEB-INF/web.xml")) {
                String texto = new String(ler(zip, entrada), StandardCharsets.UTF_8);
                webXmlLegado = texto.contains("java.sun.com/xml/ns/javaee") || texto.contains("xmlns.jcp.org/xml/ns/javaee");
            } else if (nome.equals("META-INF/context.xml")) {
                contextXml = new String(ler(zip, entrada), StandardCharsets.UTF_8);
            } else if (nome.equals("WEB-INF/sos.properties")) {
                temSosProperties = true;
                try (InputStream in = zip.getInputStream(entrada);
                        InputStreamReader leitor = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    sos.load(leitor);
                }
            }
        }

        if (entradaPerigosa) {
            itens.add(new ItemValidacao(Nivel.ERRO, "V1", "Caminhos das entradas", "O ficheiro tem entradas com caminhos suspeitos (.. ou /)."));
        }
        if (totalDescomprimido > MAX_DESCOMPRIMIDO) {
            itens.add(new ItemValidacao(Nivel.ERRO, "V1", "Tamanho descomprimido", "Descomprimido ocupa mais de 400 MB."));
        }
        itens.add(temWebInf
                ? new ItemValidacao(Nivel.OK, "V2", "Pasta WEB-INF", "Existe.")
                : new ItemValidacao(Nivel.ERRO, "V2", "Pasta WEB-INF", "Não existe: isto não é uma aplicação web."));

        if (!usaJavax.isEmpty() || webXmlLegado) {
            String onde = webXmlLegado ? "web.xml com namespace javaee (javax)" : "usa javax.servlet em " + String.join(", ", usaJavax);
            itens.add(new ItemValidacao(Nivel.ERRO, "V3", "Jakarta EE (Tomcat 10)", onde + ". Migrar para jakarta.* (ver o guia de integração)."));
        } else {
            itens.add(new ItemValidacao(Nivel.OK, "V3", "Jakarta EE (Tomcat 10)", "Não foi encontrado javax.servlet."));
        }
        if (taglibAntigo) {
            itens.add(new ItemValidacao(Nivel.AVISO, "V3", "Taglib do JSTL", "Há JSP com o URI antigo do JSTL; com JSTL 3 usar jakarta.tags.core."));
        }

        if (classes == 0) {
            itens.add(new ItemValidacao(Nivel.AVISO, "V4", "Versão do bytecode", "Não há classes em WEB-INF/classes (só JSP/estático?)."));
        } else if (maiorMajor > JAVA_MAXIMO) {
            itens.add(new ItemValidacao(Nivel.ERRO, "V4", "Versão do bytecode", "Compilado para Java " + (maiorMajor - 44) + "; o máximo é 21."));
        } else {
            itens.add(new ItemValidacao(Nivel.OK, "V4", "Versão do bytecode", "Java " + (maiorMajor - 44) + " (máximo 21), " + classes + " classes."));
        }

        if (!temSosProperties) {
            itens.add(new ItemValidacao(Nivel.AVISO, "V5", "WEB-INF/sos.properties", "Não existe; os dados vêm só do formulário."));
        } else {
            List<String> faltam = CHAVES_OBRIGATORIAS.stream().filter(c -> sos.getProperty(c, "").isBlank()).toList();
            itens.add(faltam.isEmpty()
                    ? new ItemValidacao(Nivel.OK, "V5", "WEB-INF/sos.properties", "Todos os campos obrigatórios estão preenchidos.")
                    : new ItemValidacao(Nivel.AVISO, "V5", "WEB-INF/sos.properties", "Faltam: " + String.join(", ", faltam) + "."));
            String slugDoFicheiro = sos.getProperty("sos.slug", "").trim();
            if (!slugDoFicheiro.isEmpty() && !slugDoFicheiro.equals(slug)) {
                itens.add(new ItemValidacao(Nivel.AVISO, "V5", "Slug", "sos.slug (\"" + slugDoFicheiro + "\") é diferente do slug escolhido (\"" + slug + "\")."));
            }
        }

        boolean declaraBd = Set.of("sim", "true", "yes").contains(sos.getProperty("sos.bd", "").trim().toLowerCase());
        if (declaraBd) {
            itens.add(jdbcNoLib
                    ? new ItemValidacao(Nivel.OK, "V7", "Driver JDBC", "mysql-connector encontrado em WEB-INF/lib.")
                    : new ItemValidacao(Nivel.AVISO, "V7", "Driver JDBC", "Declara base de dados mas não há mysql-connector em WEB-INF/lib."));
        }

        if (contextXml != null && contextXml.toLowerCase().contains("password")) {
            itens.add(new ItemValidacao(Nivel.AVISO, "V8", "META-INF/context.xml", "Contém credenciais; serão usadas no Tomcat partilhado."));
        }
    }

    private static byte[] ler(ZipFile zip, ZipEntry entrada) throws IOException {
        try (InputStream in = zip.getInputStream(entrada)) {
            return in.readNBytes((int) MAX_ENTRADA_LIDA);
        }
    }
}
