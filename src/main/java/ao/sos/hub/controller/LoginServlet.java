package ao.sos.hub.controller;

import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.AutenticacaoService;
import ao.sos.hub.service.AutenticacaoService.Resultado;
import ao.sos.hub.util.Csrf;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Arrays;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_IDENTIFICADOR = 100;
    private static final int MAX_PASSWORD = 128;
    private static final int INACTIVIDADE_SEGUNDOS = 30 * 60;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (utilizador(req) != null) {
            redireccionar(req, resp, "/painel");
            return;
        }
        Csrf.garantir(req.getSession(true));
        mostrar(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if (!Csrf.valido(req)) {
            Csrf.garantir(req.getSession(true));
            recusar(req, resp, HttpServletResponse.SC_FORBIDDEN, "A página expirou. Tenta outra vez.");
            return;
        }

        String identificador = parametro(req, "identificador");
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        req.setAttribute("identificador", identificador);

        if (identificador.isEmpty() || password.isEmpty()
                || identificador.length() > MAX_IDENTIFICADOR || password.length() > MAX_PASSWORD) {
            recusar(req, resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Preenche o email (ou nº de estudante) e a palavra-passe.");
            return;
        }

        char[] caracteres = password.toCharArray();
        Resultado resultado;
        try {
            resultado = autenticacao.autenticar(identificador, caracteres);
        } finally {
            Arrays.fill(caracteres, '\0');
        }

        switch (resultado.estado()) {
        case OK -> iniciarSessao(req, resp, resultado);
        case CONTA_PENDENTE -> recusar(req, resp, HttpServletResponse.SC_FORBIDDEN,
                "A tua conta ainda aguarda aprovação do administrador.");
        case CONTA_BLOQUEADA -> recusar(req, resp, HttpServletResponse.SC_FORBIDDEN,
                "A tua conta está bloqueada. Fala com o administrador da turma.");
        case BLOQUEADO -> recusar(req, resp, 429,
                "Demasiadas tentativas. Tenta outra vez dentro de " + resultado.minutosEspera() + " min.");
        default -> {
            Auditar.registar(null, identificador, req.getRemoteAddr(), "LOGIN_FALHOU", "Credenciais inválidas");
            recusar(req, resp, HttpServletResponse.SC_UNAUTHORIZED, "Email, nº de estudante ou palavra-passe incorrectos.");
        }
        }
    }

    private void iniciarSessao(HttpServletRequest req, HttpServletResponse resp, Resultado resultado)
            throws IOException {
        HttpSession sessao = req.getSession(true);
        // Novo identificador de sessão depois do login: impede a fixação de sessão.
        req.changeSessionId();
        sessao.setAttribute("utilizador", resultado.utilizador());
        sessao.setMaxInactiveInterval(INACTIVIDADE_SEGUNDOS);
        Csrf.gerar(sessao);
        Auditar.registar(resultado.utilizador().getId(), resultado.utilizador().getEmail(), req.getRemoteAddr(),
                "LOGIN", "Sessão iniciada");
        redireccionar(req, resp, "/painel");
    }

    private void recusar(HttpServletRequest req, HttpServletResponse resp, int estado, String mensagem)
            throws ServletException, IOException {
        resp.setStatus(estado);
        req.setAttribute("erro", mensagem);
        mostrar(req, resp, "login.jsp");
    }
}
