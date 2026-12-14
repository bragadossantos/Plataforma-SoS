package ao.sos.hub.filter;

import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.UserDTO;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Controlo de acesso (RF04). Só deixa passar quem fez login e tem a conta activa; as páginas /admin
 * exigem o papel ADMIN. A conta é relida da BD em cada pedido, por isso bloquear ou despromover
 * uma conta tem efeito imediato, mesmo com a sessão aberta.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/painel", "/logout", "/autor/*", "/admin/*"})
public class AuthFilter implements Filter {

    private final UserDAO utilizadores = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession sessao = req.getSession(false);
        UserDTO naSessao = sessao == null ? null : (UserDTO) sessao.getAttribute("utilizador");
        if (naSessao == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Optional<UserDTO> actual = utilizadores.procurarPorId(naSessao.getId());
        if (actual.isEmpty() || !actual.get().isActivo()) {
            sessao.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        UserDTO utilizador = actual.get().semSenha();
        sessao.setAttribute("utilizador", utilizador);

        if (req.getServletPath().startsWith("/admin") && !utilizador.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Esta área é só para administradores.");
            return;
        }
        // Páginas com dados da conta não devem ficar na cache do navegador (botão "Voltar" depois de sair).
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        chain.doFilter(request, response);
    }
}
