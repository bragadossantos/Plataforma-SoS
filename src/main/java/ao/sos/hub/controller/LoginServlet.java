package ao.sos.hub.controller;

import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.dao.UtilizadorDAO;
import ao.sos.hub.service.AutenticacaoService;
import ao.sos.hub.service.AutenticacaoService.Resultado;
import ao.sos.hub.util.Csrf;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Arrays;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/views/login.jsp";
    private static final int MAX_IDENTIFICADOR = 100;
    private static final int MAX_PASSWORD = 128;
    private static final int INACTIVIDADE_SEGUNDOS = 30 * 60;

    // SOS_AUTH_FONTE=bd lê as contas do MySQL; sem a variável usa as contas em memória.
    private final AutenticacaoService autenticacao = new AutenticacaoService(
            "bd".equals(System.getenv("SOS_AUTH_FONTE"))
                    ? new UserDAO()::procurarPorIdentificador
                    : new UtilizadorDAO()::procurarPorIdentificador);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (jaAutenticado(req)) {
            resp.sendRedirect(req.getContextPath() + "/painel");
            return;
        }
        Csrf.garantir(req.getSession(true));
        mostrar(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if (!Csrf.valido(req)) {
            Csrf.garantir(req.getSession(true));
            recusar(req, resp, HttpServletResponse.SC_FORBIDDEN, "A página expirou. Tenta outra vez.");
            return;
        }

        String identificador = valor(req, "identificador").trim();
        char[] password = valor(req, "password").toCharArray();
        req.setAttribute("identificador", identificador);

        if (identificador.isEmpty() || password.length == 0
                || identificador.length() > MAX_IDENTIFICADOR || password.length > MAX_PASSWORD) {
            recusar(req, resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Preenche o email (ou nº de estudante) e a palavra-passe.");
            return;
        }

        Resultado resultado;
        try {
            resultado = autenticacao.autenticar(identificador, password);
        } finally {
            Arrays.fill(password, '\0');
        }

        switch (resultado.estado()) {
        case OK -> iniciarSessao(req, resp, resultado);
        case CONTA_INACTIVA -> recusar(req, resp, HttpServletResponse.SC_FORBIDDEN,
                "A tua conta ainda não está activa. Fala com o administrador da turma.");
        case BLOQUEADO -> recusar(req, resp, 429,
                "Demasiadas tentativas. Tenta outra vez dentro de " + resultado.minutosEspera() + " min.");
        default -> recusar(req, resp, HttpServletResponse.SC_UNAUTHORIZED,
                "Email, nº de estudante ou palavra-passe incorrectos.");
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
        resp.sendRedirect(req.getContextPath() + "/painel");
    }

    private void recusar(HttpServletRequest req, HttpServletResponse resp, int estado, String mensagem)
            throws ServletException, IOException {
        resp.setStatus(estado);
        req.setAttribute("erro", mensagem);
        mostrar(req, resp);
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    private boolean jaAutenticado(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao != null && sessao.getAttribute("utilizador") != null;
    }

    private String valor(HttpServletRequest req, String nome) {
        String valor = req.getParameter(nome);
        return valor == null ? "" : valor;
    }
}
