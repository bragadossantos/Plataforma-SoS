package ao.sos.hub.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Token anti-CSRF: um valor aleatório guardado na sessão que tem de voltar no campo escondido
 * "_csrf" de cada formulário POST. Um site de terceiros não o consegue ler, por isso não
 * consegue submeter formulários em nome do utilizador.
 */
public final class Csrf {

    public static final String ATRIBUTO = "csrfToken";
    public static final String CAMPO = "_csrf";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Csrf() {
    }

    public static void gerar(HttpSession sessao) {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        sessao.setAttribute(ATRIBUTO, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    public static void garantir(HttpSession sessao) {
        if (sessao.getAttribute(ATRIBUTO) == null) {
            gerar(sessao);
        }
    }

    public static boolean valido(HttpServletRequest pedido) {
        HttpSession sessao = pedido.getSession(false);
        String esperado = sessao == null ? null : (String) sessao.getAttribute(ATRIBUTO);
        String recebido = pedido.getParameter(CAMPO);
        if (esperado == null || recebido == null) {
            return false;
        }
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                recebido.getBytes(StandardCharsets.UTF_8));
    }
}
