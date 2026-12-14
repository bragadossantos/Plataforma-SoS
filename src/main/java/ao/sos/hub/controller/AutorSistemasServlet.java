package ao.sos.hub.controller;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.UserDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/** "Os meus sistemas": lista dos sistemas do autor e detalhe com o relatório de validação de cada versão. */
@WebServlet(name = "AutorSistemasServlet", urlPatterns = "/autor/sistemas/*")
public class AutorSistemasServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDTO eu = utilizador(req);
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            req.setAttribute("meus", sistemas.doAutor(eu.getId()));
            mostrar(req, resp, "autor-sistemas.jsp");
            return;
        }

        long id;
        try {
            id = Long.parseLong(caminho.substring(1));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Optional<Sistema> encontrado = sistemas.porId(id);
        if (encontrado.isEmpty() || (!eu.isAdmin() && encontrado.get().getAutorId() != eu.getId())) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("sistema", encontrado.get());
        req.setAttribute("versoes", versoes.doSistema(id));
        mostrar(req, resp, "autor-sistema.jsp");
    }
}
