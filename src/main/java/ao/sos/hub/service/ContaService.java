package ao.sos.hub.service;

import ao.sos.hub.dao.PerfilDAO;
import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.util.Config;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;
import ao.sos.hub.util.PasswordHasher;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/** Registo de autores (RF01) e gestão de utilizadores pelo administrador: criar, editar, perfil, estado, eliminar. */
public class ContaService {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NUMERO = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private record Dados(String nome, String numeroEstudante, String email) {
    }

    private final UserDAO dao = new UserDAO();
    private final PerfilDAO perfis = new PerfilDAO();

    /** Auto-registo: cria uma conta de autor em estado PENDENTE. */
    public void registar(String nome, String numeroEstudante, String email, String password, String confirmacao) {
        Dados dados = validar(nome, numeroEstudante, email);
        validarPassword(password, confirmacao);
        if (dao.existeEmailOuNumero(dados.email(), dados.numeroEstudante())) {
            throw new ErroNegocio("Já existe uma conta com esse email ou número de estudante.");
        }
        inserir(dados, "AUTOR", UserDTO.ESTADO_PENDENTE, password);
    }

    /** Criação pelo administrador: a conta já fica activa e com o perfil escolhido. */
    public void criar(String nome, String numeroEstudante, String email, String perfil, String password, String confirmacao) {
        Dados dados = validar(nome, numeroEstudante, email);
        exigirPerfil(perfil);
        validarPassword(password, confirmacao);
        if (dao.existeEmailOuNumero(dados.email(), dados.numeroEstudante())) {
            throw new ErroNegocio("Já existe uma conta com esse email ou número de estudante.");
        }
        inserir(dados, perfil, UserDTO.ESTADO_ACTIVO, password);
    }

    public void actualizar(long id, String nome, String numeroEstudante, String email, String perfil) {
        UserDTO alvo = obter(id);
        Dados dados = validar(nome, numeroEstudante, email);
        exigirPerfil(perfil);
        if (dao.existeOutroComEmailOuNumero(id, dados.email(), dados.numeroEstudante())) {
            throw new ErroNegocio("Outra conta já usa esse email ou número de estudante.");
        }
        protegerUltimoAdministrador(alvo, !"ADMIN".equals(perfil));
        try {
            dao.actualizarDados(id, dados.nome(), dados.numeroEstudante(), dados.email(), perfil);
        } catch (ErroPlataforma e) {
            if (Db.eDuplicado(e)) {
                throw new ErroNegocio("Outra conta já usa esse email ou número de estudante.");
            }
            throw e;
        }
    }

    public UserDTO obter(long id) {
        return dao.procurarPorId(id).orElseThrow(() -> new ErroNegocio("A conta não existe."));
    }

    public void definirEstado(UserDTO quemFaz, long id, String estado) {
        UserDTO alvo = obter(id);
        if (quemFaz.getId() == id && !UserDTO.ESTADO_ACTIVO.equals(estado)) {
            throw new ErroNegocio("Não podes bloquear a tua própria conta.");
        }
        protegerUltimoAdministrador(alvo, !UserDTO.ESTADO_ACTIVO.equals(estado));
        dao.definirEstado(id, estado);
    }

    /** Elimina a conta. Não se elimina a própria conta, o último administrador nem quem já submeteu sistemas. */
    public void apagar(UserDTO quemFaz, long id) {
        UserDTO alvo = obter(id);
        if (quemFaz.getId() == id) {
            throw new ErroNegocio("Não podes eliminar a tua própria conta.");
        }
        protegerUltimoAdministrador(alvo, true);
        if (dao.contarSistemasDoAutor(id) > 0) {
            throw new ErroNegocio("Esta conta tem sistemas associados; bloqueia-a em vez de a eliminar.");
        }
        dao.apagar(id);
    }

    /** Define uma password temporária e devolve-a (só aparece uma vez, ao administrador). */
    public String reporPassword(long id) {
        obter(id);
        StringBuilder temporaria = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            if (i > 0 && i % 4 == 0) {
                temporaria.append('-');
            }
            temporaria.append(ALFABETO.charAt(ALEATORIO.nextInt(ALFABETO.length())));
        }
        dao.definirPassword(id, PasswordHasher.gerarHash(temporaria.toString().toCharArray()));
        return temporaria.toString();
    }

    private void inserir(Dados dados, String perfil, String estado, String password) {
        UserDTO novo = new UserDTO();
        novo.setNome(dados.nome());
        novo.setNumeroEstudante(dados.numeroEstudante());
        novo.setEmail(dados.email());
        novo.setSenha(PasswordHasher.gerarHash(password.toCharArray()));
        novo.setPapel(perfil);
        novo.setEstado(estado);
        try {
            dao.inserir(novo);
        } catch (ErroPlataforma e) {
            if (Db.eDuplicado(e)) {
                throw new ErroNegocio("Já existe uma conta com esse email ou número de estudante.");
            }
            throw e;
        }
    }

    private Dados validar(String nome, String numeroEstudante, String email) {
        String n = nome == null ? "" : nome.trim();
        String num = numeroEstudante == null ? "" : numeroEstudante.trim();
        String mail = email == null ? "" : email.trim().toLowerCase();
        if (n.length() < 3 || n.length() > 120) {
            throw new ErroNegocio("Escreve o nome completo (3 a 120 caracteres).");
        }
        if (!NUMERO.matcher(num).matches()) {
            throw new ErroNegocio("O número de estudante deve ter 4 a 20 letras ou números.");
        }
        if (mail.length() > 160 || !EMAIL.matcher(mail).matches()) {
            throw new ErroNegocio("Escreve um email válido.");
        }
        String dominio = Config.obter("registo.dominio", "");
        if (!dominio.isEmpty() && !mail.endsWith("@" + dominio)) {
            throw new ErroNegocio("Usa o email institucional (@" + dominio + ").");
        }
        return new Dados(n, num, mail);
    }

    private static void validarPassword(String password, String confirmacao) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new ErroNegocio("A palavra-passe deve ter entre 8 e 128 caracteres.");
        }
        if (!password.equals(confirmacao)) {
            throw new ErroNegocio("As duas palavras-passe não são iguais.");
        }
    }

    private void exigirPerfil(String perfil) {
        if (perfil == null || !perfis.existe(perfil)) {
            throw new ErroNegocio("O perfil escolhido não existe.");
        }
    }

    /** A plataforma nunca pode ficar sem um administrador activo: bloquear, despromover ou eliminar o último é recusado. */
    private void protegerUltimoAdministrador(UserDTO alvo, boolean deixaDeSerAdministradorActivo) {
        if (deixaDeSerAdministradorActivo && "ADMIN".equals(alvo.getPapel()) && alvo.isActivo()
                && dao.contarAdministradoresActivos() <= 1) {
            throw new ErroNegocio("A plataforma tem de ter pelo menos um administrador activo.");
        }
    }
}
