package ao.sos.hub.controller;

import ao.sos.hub.dao.AuditoriaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Registo de auditoria (RF33): últimas acções na plataforma. */
@WebServlet(name = "AdminAuditoriaServlet", urlPatterns = "/admin/auditoria")
public class AdminAuditoriaServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final AuditoriaDAO auditoria = new AuditoriaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("registos", auditoria.ultimos(200));
        mostrar(req, resp, "admin-auditoria.jsp");
    }
}
