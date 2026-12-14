package ao.sos.hub.controller;

import ao.sos.hub.service.Auditar;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Terminar sessão muda o estado do servidor, por isso só se aceita POST com token.
        redireccionar(req, resp, "/login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!csrfValido(req, resp)) {
            return;
        }
        Auditar.registar(req, "LOGOUT", "Sessão terminada");
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        redireccionar(req, resp, "/login?saiu=1");
    }
}
