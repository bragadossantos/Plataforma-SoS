package ao.sos.hub.filter;

import ao.sos.hub.dao.PerfilDAO;
import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.Permissao;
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
import java.util.Set;

/**
 * Controlo de acessos (RF04). Só deixa passar quem fez login e tem a conta activa, e cada área exige uma
 * permissão do perfil do utilizador. A conta e as permissões são relidas da BD em cada pedido, por isso
 * bloquear uma conta ou retirar uma permissão tem efeito imediato, mesmo com a sessão aberta.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/painel", "/logout", "/autor/*", "/admin/*"})
public class AuthFilter implements Filter {

    private final UserDAO utilizadores = new UserDAO();
    private final PerfilDAO perfis = new PerfilDAO();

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
        Set<String> permissoes = perfis.permissoesDe(utilizador.getPapel());
        sessao.setAttribute("utilizador", utilizador);
        sessao.setAttribute("permissoes", permissoes);

        Permissao exigida = permissaoExigida(req.getServletPath());
        if (exigida != null && !permissoes.contains(exigida.name())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "O teu perfil não tem a permissão \"" + exigida.getTitulo() + "\".");
            return;
        }
        // Páginas com dados da conta não devem ficar na cache do navegador (botão "Voltar" depois de sair).
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        chain.doFilter(request, response);
    }

    /** Que permissão cada área exige. /painel e /logout só pedem sessão. */
    private static Permissao permissaoExigida(String caminho) {
        if (caminho.startsWith("/admin/contas")) {
            return Permissao.CONTAS_GERIR;
        }
        if (caminho.startsWith("/admin/perfis")) {
            return Permissao.PERFIS_GERIR;
        }
        if (caminho.startsWith("/admin/sistemas")) {
            return Permissao.SISTEMAS_GERIR;
        }
        if (caminho.startsWith("/admin/auditoria")) {
            return Permissao.AUDITORIA_VER;
        }
        if (caminho.startsWith("/autor/")) {
            return Permissao.SISTEMAS_SUBMETER;
        }
        if (caminho.startsWith("/admin")) {
            return Permissao.PERFIS_GERIR; // qualquer outra página de administração: só quem gere perfis
        }
        return null;
    }
}
