package ao.sos.hub.controller;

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

/** O administrador aprova, bloqueia e reactiva contas (RF03) e repõe passwords (RF05). */
@WebServlet(name = "AdminContasServlet", urlPatterns = "/admin/contas")
public class AdminContasServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO utilizadores = new UserDAO();
    private final ContaService contas = new ContaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("contas", utilizadores.listar());
        mostrar(req, resp, "admin-contas.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!csrfValido(req, resp)) {
            return;
        }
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
        redireccionar(req, resp, "/admin/contas");
    }
}
