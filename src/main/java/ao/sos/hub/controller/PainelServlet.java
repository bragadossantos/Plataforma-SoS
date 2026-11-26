package ao.sos.hub.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página de entrada depois do login. O AuthFilter garante que só chega aqui quem tem sessão. */
@WebServlet(name = "PainelServlet", urlPatterns = "/painel")
public class PainelServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/painel.jsp").forward(req, resp);
    }
}
