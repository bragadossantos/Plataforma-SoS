package ao.sos.hub.service;

import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.util.Config;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;
import ao.sos.hub.util.PasswordHasher;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/** Registo de autores (RF01) e gestão de contas pelo administrador (RF03, RF05). */
public class ContaService {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NUMERO = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UserDAO dao = new UserDAO();

    /** Cria uma conta de autor em estado PENDENTE. Lança ErroNegocio se os dados forem inválidos. */
    public void registar(String nome, String numeroEstudante, String email, String password, String confirmacao) {
        nome = nome == null ? "" : nome.trim();
        numeroEstudante = numeroEstudante == null ? "" : numeroEstudante.trim();
        email = email == null ? "" : email.trim().toLowerCase();

        if (nome.length() < 3 || nome.length() > 120) {
            throw new ErroNegocio("Escreve o teu nome completo (3 a 120 caracteres).");
        }
        if (!NUMERO.matcher(numeroEstudante).matches()) {
            throw new ErroNegocio("O número de estudante deve ter 4 a 20 letras ou números.");
        }
        if (email.length() > 160 || !EMAIL.matcher(email).matches()) {
            throw new ErroNegocio("Escreve um email válido.");
        }
        String dominio = Config.obter("registo.dominio", "");
        if (!dominio.isEmpty() && !email.endsWith("@" + dominio)) {
            throw new ErroNegocio("Usa o teu email institucional (@" + dominio + ").");
        }
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new ErroNegocio("A palavra-passe deve ter entre 8 e 128 caracteres.");
        }
        if (!password.equals(confirmacao)) {
            throw new ErroNegocio("As duas palavras-passe não são iguais.");
        }
        if (dao.existeEmailOuNumero(email, numeroEstudante)) {
            throw new ErroNegocio("Já existe uma conta com esse email ou número de estudante.");
        }

        UserDTO novo = new UserDTO();
        novo.setNome(nome);
        novo.setNumeroEstudante(numeroEstudante);
        novo.setEmail(email);
        novo.setSenha(PasswordHasher.gerarHash(password.toCharArray()));
        novo.setPapel("AUTOR");
        novo.setEstado(UserDTO.ESTADO_PENDENTE);
        try {
            dao.inserir(novo);
        } catch (ErroPlataforma e) {
            if (Db.eDuplicado(e)) {
                throw new ErroNegocio("Já existe uma conta com esse email ou número de estudante.");
            }
            throw e;
        }
    }

    public UserDTO obter(long id) {
        return dao.procurarPorId(id).orElseThrow(() -> new ErroNegocio("A conta não existe."));
    }

    public void definirEstado(UserDTO admin, long id, String estado) {
        if (admin.getId() == id && !UserDTO.ESTADO_ACTIVO.equals(estado)) {
            throw new ErroNegocio("Não podes bloquear a tua própria conta.");
        }
        obter(id);
        dao.definirEstado(id, estado);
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
}
