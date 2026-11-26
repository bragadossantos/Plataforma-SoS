package ao.sos.hub.filter;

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

/** Só deixa passar quem já fez login; os outros vão para /login. */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/painel", "/logout"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession sessao = req.getSession(false);
        if (sessao == null || sessao.getAttribute("utilizador") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        // Páginas com dados da conta não devem ficar na cache do navegador (botão "Voltar" depois de sair).
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        chain.doFilter(request, response);
    }
}
