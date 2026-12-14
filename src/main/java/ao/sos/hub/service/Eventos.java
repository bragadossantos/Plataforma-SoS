package ao.sos.hub.service;

import ao.sos.hub.dao.EventoDAO;
import ao.sos.hub.model.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Regista os passos de cada processo (sistema) para se poder acompanhar o progresso. Nunca bloqueia a acção. */
public final class Eventos {

    private static final Logger LOG = Logger.getLogger(Eventos.class.getName());
    private static final EventoDAO DAO = new EventoDAO();

    private Eventos() {
    }

    public static void registar(HttpServletRequest pedido, long sistemaId, String evento, String detalhe) {
        HttpSession sessao = pedido.getSession(false);
        UserDTO utilizador = sessao == null ? null : (UserDTO) sessao.getAttribute("utilizador");
        registar(sistemaId, utilizador == null ? null : utilizador.getEmail(), evento, detalhe);
    }

    public static void registar(long sistemaId, String utilizador, String evento, String detalhe) {
        try {
            DAO.registar(sistemaId, utilizador, evento, detalhe);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Não foi possível registar o evento: " + e.getMessage());
        }
    }
}
