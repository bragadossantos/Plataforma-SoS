package ao.sos.hub.controller;

import ao.sos.hub.dao.EventoDAO;
import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.service.Eventos;
import ao.sos.hub.service.SubmissaoService;
import ao.sos.hub.service.SubmissaoService.Pedido;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * "Os meus sistemas": consulta (pesquisa e filtro por estado), detalhe com o progresso, o histórico e o
 * relatório de validação, e actualização dos dados do sistema.
 */
@WebServlet(name = "AutorSistemasServlet", urlPatterns = "/autor/sistemas/*")
public class AutorSistemasServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;
    private static final Set<String> ESTADOS = Set.of("SUBMETIDA", "VALIDADA", "REJEITADA", "ACTIVA", "PARADA", "FALHOU", "REMOVIDA");

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();
    private final EventoDAO eventos = new EventoDAO();
    private final SubmissaoService submissao = new SubmissaoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDTO eu = utilizador(req);
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            String estado = parametro(req, "estado");
            req.setAttribute("meus", sistemas.pesquisar(parametro(req, "q"), ESTADOS.contains(estado) ? estado : "", eu.getId()));
            req.setAttribute("q", parametro(req, "q"));
            req.setAttribute("estadoEscolhido", estado);
            mostrar(req, resp, "autor-sistemas.jsp");
            return;
        }

        boolean editar = caminho.endsWith("/editar");
        Optional<Sistema> encontrado = idDoCaminho(caminho).flatMap(sistemas::porId)
                .filter(s -> tem(req, Permissao.SISTEMAS_GERIR) || s.getAutorId() == eu.getId());
        if (encontrado.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Sistema sistema = encontrado.get();
        req.setAttribute("sistema", sistema);
        if (editar) {
            mostrar(req, resp, "autor-sistema-editar.jsp");
            return;
        }
        req.setAttribute("versoes", versoes.doSistema(sistema.getId()));
        req.setAttribute("eventos", eventos.doSistema(sistema.getId()));
        mostrar(req, resp, "autor-sistema.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!csrfValido(req, resp)) {
            return;
        }
        UserDTO eu = utilizador(req);
        String caminho = req.getPathInfo();
        Optional<Sistema> encontrado = idDoCaminho(caminho).flatMap(sistemas::porId);
        if (caminho == null || !caminho.endsWith("/editar") || encontrado.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Sistema sistema = encontrado.get();
        try {
            submissao.actualizarDados(eu, tem(req, Permissao.SISTEMAS_GERIR), sistema, new Pedido(sistema.getSlug(),
                    parametro(req, "nome"), parametro(req, "descricao"), parametro(req, "categoria"), sistema.getTipo(),
                    parametro(req, "urlExterna"), parametro(req, "demoCredenciais"), parametro(req, "autores")));
            Auditar.registar(req, "SISTEMA_EDITADO", sistema.getSlug());
            Eventos.registar(req, sistema.getId(), "Dados actualizados", "Nome, descrição, categoria ou autores alterados.");
            mensagem(req, "ok", "Dados do sistema actualizados.");
            redireccionar(req, resp, "/autor/sistemas/" + sistema.getId());
        } catch (ErroNegocio e) {
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("sistema", sistema);
            req.setAttribute("valores", java.util.Map.of("nome", parametro(req, "nome"),
                    "descricao", parametro(req, "descricao"), "categoria", parametro(req, "categoria"),
                    "urlExterna", parametro(req, "urlExterna"), "demoCredenciais", parametro(req, "demoCredenciais"),
                    "autores", parametro(req, "autores")));
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp, "autor-sistema-editar.jsp");
        }
    }

    /** O id é o primeiro segmento do caminho: /12 ou /12/editar. */
    private Optional<Long> idDoCaminho(String caminho) {
        if (caminho == null || caminho.length() < 2) {
            return Optional.empty();
        }
        String[] partes = caminho.substring(1).split("/");
        try {
            return Optional.of(Long.parseLong(partes[0]));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
