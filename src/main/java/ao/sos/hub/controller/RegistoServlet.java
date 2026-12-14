package ao.sos.hub.controller;

import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.ContaService;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.util.Csrf;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Registo de autor (RF01). A conta fica PENDENTE até o administrador a aprovar. */
@WebServlet(name = "RegistoServlet", urlPatterns = "/registo")
public class RegistoServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ContaService contas = new ContaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (utilizador(req) != null) {
            redireccionar(req, resp, "/painel");
            return;
        }
        Csrf.garantir(req.getSession(true));
        mostrar(req, resp, "registo.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!csrfValido(req, resp)) {
            return;
        }
        String nome = parametro(req, "nome");
        String numero = parametro(req, "numeroEstudante");
        String email = parametro(req, "email");
        try {
            contas.registar(nome, numero, email, req.getParameter("password"), req.getParameter("confirmacao"));
        } catch (ErroNegocio e) {
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("nome", nome);
            req.setAttribute("numeroEstudante", numero);
            req.setAttribute("email", email);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp, "registo.jsp");
            return;
        }
        Auditar.registar(null, email, req.getRemoteAddr(), "REGISTO", "Conta criada (pendente): " + numero);
        mensagem(req, "ok", "Conta criada. Assim que o administrador a aprovar, já podes entrar.");
        redireccionar(req, resp, "/login");
    }
}
