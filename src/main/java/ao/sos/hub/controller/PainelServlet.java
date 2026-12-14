package ao.sos.hub.controller;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.model.UserDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Painel inicial depois do login: resumo da conta e, para o administrador, o que está à espera de decisão. */
@WebServlet(name = "PainelServlet", urlPatterns = "/painel")
public class PainelServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();
    private final UserDAO utilizadores = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDTO eu = utilizador(req);
        req.setAttribute("meus", sistemas.doAutor(eu.getId()));
        if (tem(req, Permissao.SISTEMAS_GERIR) || tem(req, Permissao.CONTAS_GERIR)) {
            req.setAttribute("contasPendentes", utilizadores.contarPorEstado(UserDTO.ESTADO_PENDENTE));
            req.setAttribute("versoesPorAprovar", versoes.contarPorAprovar());
            req.setAttribute("sistemasActivos", sistemas.contarPorEstado("ACTIVA"));
            req.setAttribute("sistemasNoAr", sistemas.contarSaude("NO_AR") + sistemas.contarSaude("LENTO"));
            req.setAttribute("sistemasEmBaixo", sistemas.contarSaude("EM_BAIXO"));
        }
        mostrar(req, resp, "painel.jsp");
    }
}
