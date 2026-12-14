package ao.sos.hub.controller;

import ao.sos.hub.dao.PerfilDAO;
import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.ContaService;
import ao.sos.hub.service.ErroNegocio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * Gestão de utilizadores (permissão CONTAS_GERIR): lista com pesquisa, criar, editar, mudar de perfil,
 * activar, bloquear, eliminar e repor password.
 */
@WebServlet(name = "AdminContasServlet", urlPatterns = "/admin/contas/*")
public class AdminContasServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;
    private static final Set<String> ESTADOS = Set.of("PENDENTE", "ACTIVO", "BLOQUEADO");

    private final UserDAO utilizadores = new UserDAO();
    private final PerfilDAO perfis = new PerfilDAO();
    private final ContaService contas = new ContaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            String estado = parametro(req, "estado");
            String perfil = parametro(req, "perfil");
            req.setAttribute("contas", utilizadores.pesquisar(parametro(req, "q"), ESTADOS.contains(estado) ? estado : "", perfil));
            req.setAttribute("perfis", perfis.listar());
            req.setAttribute("q", parametro(req, "q"));
            req.setAttribute("estadoEscolhido", estado);
            req.setAttribute("perfilEscolhido", perfil);
            mostrar(req, resp, "admin-contas.jsp");
            return;
        }
        req.setAttribute("perfis", perfis.listar());
        if (caminho.equals("/novo")) {
            mostrar(req, resp, "admin-conta-form.jsp");
            return;
        }
        Optional<UserDTO> alvo = idDoCaminho(caminho).flatMap(utilizadores::procurarPorId);
        if (alvo.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("alvo", alvo.get());
        mostrar(req, resp, "admin-conta-form.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!csrfValido(req, resp)) {
            return;
        }
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            accaoSobreConta(req);
            redireccionar(req, resp, "/admin/contas");
            return;
        }
        try {
            if (caminho.equals("/novo")) {
                contas.criar(parametro(req, "nome"), parametro(req, "numeroEstudante"), parametro(req, "email"),
                        parametro(req, "perfil"), req.getParameter("password"), req.getParameter("confirmacao"));
                Auditar.registar(req, "CONTA_CRIADA", parametro(req, "email"));
                mensagem(req, "ok", "Conta criada e activa.");
            } else {
                Optional<Long> id = idDoCaminho(caminho);
                if (id.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                contas.actualizar(id.get(), parametro(req, "nome"), parametro(req, "numeroEstudante"),
                        parametro(req, "email"), parametro(req, "perfil"));
                Auditar.registar(req, "CONTA_EDITADA", parametro(req, "email") + " · perfil " + parametro(req, "perfil"));
                mensagem(req, "ok", "Dados da conta actualizados.");
            }
            redireccionar(req, resp, "/admin/contas");
        } catch (ErroNegocio e) {
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("perfis", perfis.listar());
            req.setAttribute("valores", java.util.Map.of("nome", parametro(req, "nome"),
                    "numeroEstudante", parametro(req, "numeroEstudante"), "email", parametro(req, "email"),
                    "perfil", parametro(req, "perfil")));
            idDoCaminho(caminho).flatMap(utilizadores::procurarPorId).ifPresent(u -> req.setAttribute("alvo", u));
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp, "admin-conta-form.jsp");
        }
    }

    private void accaoSobreConta(HttpServletRequest req) {
        UserDTO admin = utilizador(req);
        try {
            long id = numero(parametro(req, "id"));
            UserDTO alvo = contas.obter(id);
            switch (parametro(req, "accao")) {
            case "aprovar", "reactivar" -> {
                contas.definirEstado(admin, id, UserDTO.ESTADO_ACTIVO);
                Auditar.registar(req, "CONTA_ACTIVADA", alvo.getEmail());
                mensagem(req, "ok", "Conta de " + alvo.getNome() + " activada.");
            }
            case "bloquear" -> {
                contas.definirEstado(admin, id, UserDTO.ESTADO_BLOQUEADO);
                Auditar.registar(req, "CONTA_BLOQUEADA", alvo.getEmail());
                mensagem(req, "ok", "Conta de " + alvo.getNome() + " bloqueada.");
            }
            case "apagar" -> {
                contas.apagar(admin, id);
                Auditar.registar(req, "CONTA_ELIMINADA", alvo.getEmail());
                mensagem(req, "ok", "Conta de " + alvo.getNome() + " eliminada.");
            }
            case "repor" -> {
                String temporaria = contas.reporPassword(id);
                Auditar.registar(req, "PASSWORD_REPOSTA", alvo.getEmail());
                mensagem(req, "aviso", "Password temporária de " + alvo.getNome() + ": " + temporaria
                        + " (só aparece agora; entrega-a em privado).");
            }
            default -> throw new ErroNegocio("Acção desconhecida.");
            }
        } catch (ErroNegocio e) {
            mensagem(req, "erro", e.getMessage());
        }
    }

    private Optional<Long> idDoCaminho(String caminho) {
        if (caminho == null || caminho.length() < 2) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(caminho.substring(1)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
