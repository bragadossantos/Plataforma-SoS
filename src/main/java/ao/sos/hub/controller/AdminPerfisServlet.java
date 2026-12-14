package ao.sos.hub.controller;

import ao.sos.hub.dao.PerfilDAO;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.service.PerfilService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Gestão de perfis e permissões (permissão PERFIS_GERIR): o administrador decide o que cada perfil pode fazer. */
@WebServlet(name = "AdminPerfisServlet", urlPatterns = "/admin/perfis")
public class AdminPerfisServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final PerfilDAO perfis = new PerfilDAO();
    private final PerfilService servico = new PerfilService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("perfis", perfis.listar());
        req.setAttribute("permissoes", Permissao.values());
        mostrar(req, resp, "admin-perfis.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!csrfValido(req, resp)) {
            return;
        }
        Set<String> escolhidas = new HashSet<>();
        String[] valores = req.getParameterValues("permissoes");
        if (valores != null) {
            escolhidas.addAll(Arrays.asList(valores));
        }
        String codigo = parametro(req, "codigo");
        try {
            switch (parametro(req, "accao")) {
            case "criar" -> {
                servico.criar(codigo, parametro(req, "nome"), parametro(req, "descricao"), escolhidas);
                Auditar.registar(req, "PERFIL_CRIADO", codigo.toUpperCase() + ": " + escolhidas);
                mensagem(req, "ok", "Perfil criado.");
            }
            case "guardar" -> {
                servico.actualizar(codigo, parametro(req, "nome"), parametro(req, "descricao"), escolhidas);
                Auditar.registar(req, "PERFIL_ACTUALIZADO", codigo + ": " + escolhidas);
                mensagem(req, "ok", "Perfil " + codigo + " actualizado. As permissões valem já no próximo pedido de cada utilizador.");
            }
            case "apagar" -> {
                servico.apagar(codigo);
                Auditar.registar(req, "PERFIL_APAGADO", codigo);
                mensagem(req, "ok", "Perfil apagado.");
            }
            default -> throw new ErroNegocio("Acção desconhecida.");
            }
        } catch (ErroNegocio e) {
            mensagem(req, "erro", e.getMessage());
        }
        redireccionar(req, resp, "/admin/perfis");
    }
}
