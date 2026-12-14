package ao.sos.hub.controller;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.model.Sistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/** Página de detalhe de um sistema (RF11): /sistemas/<slug>. */
@WebServlet(name = "SistemaPublicoServlet", urlPatterns = "/sistemas/*")
public class SistemaPublicoServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String caminho = req.getPathInfo();
        String slug = caminho == null ? "" : caminho.replace("/", "");
        Optional<Sistema> encontrado = slug.isEmpty() ? Optional.empty() : sistemas.porSlug(slug);
        if (encontrado.isEmpty() || !encontrado.get().isPublico()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Esse sistema não existe ou não está publicado.");
            return;
        }
        Sistema sistema = encontrado.get();
        req.setAttribute("sistema", sistema);
        req.setAttribute("versoes", versoes.doSistema(sistema.getId()).stream()
                .filter(v -> "ACTIVA".equals(v.getEstado()) || "SUBSTITUIDA".equals(v.getEstado())).toList());
        mostrar(req, resp, "sistema.jsp");
    }
}
