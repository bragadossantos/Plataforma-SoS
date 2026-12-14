package ao.sos.hub.service;

import ao.sos.hub.dao.AuditoriaDAO;
import ao.sos.hub.model.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Regista no auditoria "quem fez o quê e quando" (RF33). Uma falha ao auditar nunca bloqueia a acção. */
public final class Auditar {

    private static final Logger LOG = Logger.getLogger(Auditar.class.getName());
    private static final AuditoriaDAO DAO = new AuditoriaDAO();

    private Auditar() {
    }

    public static void registar(HttpServletRequest pedido, String accao, String detalhe) {
        HttpSession sessao = pedido.getSession(false);
        UserDTO utilizador = sessao == null ? null : (UserDTO) sessao.getAttribute("utilizador");
        registar(utilizador == null ? null : utilizador.getId(), utilizador == null ? null : utilizador.getEmail(),
                pedido.getRemoteAddr(), accao, detalhe);
    }

    public static void registar(Long utilizadorId, String utilizador, String ip, String accao, String detalhe) {
        try {
            DAO.registar(utilizadorId, utilizador, accao, detalhe, ip);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Não foi possível registar a auditoria: " + e.getMessage());
        }
    }
}
