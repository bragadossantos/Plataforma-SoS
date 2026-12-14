package ao.sos.hub.controller;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.model.Sistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Portal público (RF10, RF12): lista os sistemas no ar ou parados, com pesquisa e filtro por categoria. */
@WebServlet(name = "PortalServlet", urlPatterns = {""})
public class PortalServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SistemaDAO sistemas = new SistemaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String texto = parametro(req, "q");
        String categoria = parametro(req, "categoria");
        List<Sistema> lista = sistemas.publicos(texto, categoria);

        req.setAttribute("sistemas", lista);
        req.setAttribute("categorias", sistemas.categoriasPublicas());
        req.setAttribute("q", texto);
        req.setAttribute("categoriaEscolhida", categoria);
        req.setAttribute("totalNoAr", lista.stream().filter(s -> "No ar".equals(s.getEstadoPublico())).count());
        mostrar(req, resp, "portal.jsp");
    }
}
