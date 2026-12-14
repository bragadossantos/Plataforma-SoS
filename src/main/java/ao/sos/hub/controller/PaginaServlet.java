package ao.sos.hub.controller;

import ao.sos.hub.model.Permissao;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.util.Csrf;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/** Base dos controladores da plataforma: vistas, mensagens "flash" e verificação do token CSRF. */
public abstract class PaginaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTAS = "/WEB-INF/views/";

    protected UserDTO utilizador(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao == null ? null : (UserDTO) sessao.getAttribute("utilizador");
    }

    /** Diz se o utilizador da sessão tem a permissão (o AuthFilter relê-as da BD em cada pedido). */
    protected boolean tem(HttpServletRequest req, Permissao permissao) {
        HttpSession sessao = req.getSession(false);
        Object permissoes = sessao == null ? null : sessao.getAttribute("permissoes");
        return permissoes instanceof Set<?> conjunto && conjunto.contains(permissao.name());
    }

    /** Mostra uma vista JSP. A mensagem flash pendente (se houver) passa para o pedido e é apagada. */
    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            Csrf.garantir(sessao);
            String[] flash = (String[]) sessao.getAttribute("flash");
            if (flash != null) {
                req.setAttribute("flashTipo", flash[0]);
                req.setAttribute("flashTexto", flash[1]);
                sessao.removeAttribute("flash");
            }
        }
        req.getRequestDispatcher(VISTAS + vista).forward(req, resp);
    }

    /** Guarda uma mensagem para a próxima página. Tipos: ok, aviso, erro. */
    protected void mensagem(HttpServletRequest req, String tipo, String texto) {
        req.getSession(true).setAttribute("flash", new String[] {tipo, texto});
    }

    protected void redireccionar(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    /** Responde 403 e devolve false se o token CSRF do formulário não bater com o da sessão. */
    protected boolean csrfValido(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Csrf.valido(req)) {
            return true;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "A página expirou. Volta atrás, recarrega e tenta outra vez.");
        return false;
    }

    protected long numero(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException | NullPointerException e) {
            throw new ErroNegocio("Identificador inválido.");
        }
    }

    protected String parametro(HttpServletRequest req, String nome) {
        String valor = req.getParameter(nome);
        return valor == null ? "" : valor.trim();
    }
}
