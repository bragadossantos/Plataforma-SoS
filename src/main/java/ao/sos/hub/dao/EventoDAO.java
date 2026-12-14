package ao.sos.hub.dao;

import ao.sos.hub.util.Datas;
import ao.sos.hub.util.Db;

import java.time.LocalDateTime;
import java.util.List;

/** Histórico de um processo (sistema): cada passo fica registado para se poder acompanhar o progresso. */
public class EventoDAO {

    /** Um passo do histórico. */
    public static class Evento {
        private final String utilizador;
        private final String evento;
        private final String detalhe;
        private final LocalDateTime quando;

        Evento(String utilizador, String evento, String detalhe, LocalDateTime quando) {
            this.utilizador = utilizador;
            this.evento = evento;
            this.detalhe = detalhe;
            this.quando = quando;
        }

        public String getUtilizador() { return utilizador; }
        public String getEvento() { return evento; }
        public String getDetalhe() { return detalhe; }
        public String getQuandoTexto() { return Datas.formatar(quando); }
    }

    public void registar(long sistemaId, String utilizador, String evento, String detalhe) {
        Db.executar("INSERT INTO eventos_sistema (sistema_id, utilizador, evento, detalhe) VALUES (?, ?, ?, ?)",
                sistemaId, utilizador, evento, detalhe == null || detalhe.length() <= 500 ? detalhe : detalhe.substring(0, 500));
    }

    public List<Evento> doSistema(long sistemaId) {
        return Db.listar("SELECT utilizador, evento, detalhe, quando FROM eventos_sistema WHERE sistema_id = ? ORDER BY id DESC LIMIT 100",
                rs -> new Evento(rs.getString("utilizador"), rs.getString("evento"), rs.getString("detalhe"),
                        rs.getObject("quando", LocalDateTime.class)), sistemaId);
    }
}
