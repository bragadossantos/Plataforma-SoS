package ao.sos.hub.dao;

import ao.sos.hub.util.Datas;
import ao.sos.hub.util.Db;

import java.time.LocalDateTime;
import java.util.List;

public class AuditoriaDAO {

    /** Uma linha do registo de auditoria. */
    public static class Registo {
        private final String utilizador;
        private final String accao;
        private final String detalhe;
        private final String ip;
        private final LocalDateTime quando;

        Registo(String utilizador, String accao, String detalhe, String ip, LocalDateTime quando) {
            this.utilizador = utilizador;
            this.accao = accao;
            this.detalhe = detalhe;
            this.ip = ip;
            this.quando = quando;
        }

        public String getUtilizador() { return utilizador; }
        public String getAccao() { return accao; }
        public String getDetalhe() { return detalhe; }
        public String getIp() { return ip; }
        public String getQuandoTexto() { return Datas.formatar(quando); }
    }

    public void registar(Long utilizadorId, String utilizador, String accao, String detalhe, String ip) {
        Db.executar("INSERT INTO auditoria (utilizador_id, utilizador, accao, detalhe, ip) VALUES (?, ?, ?, ?, ?)",
                utilizadorId, utilizador, accao, cortar(detalhe, 500), ip);
    }

    public List<Registo> ultimos(int limite) {
        return Db.listar("SELECT utilizador, accao, detalhe, ip, quando FROM auditoria ORDER BY id DESC LIMIT ?",
                rs -> new Registo(rs.getString("utilizador"), rs.getString("accao"), rs.getString("detalhe"),
                        rs.getString("ip"), rs.getObject("quando", LocalDateTime.class)), limite);
    }

    private static String cortar(String texto, int max) {
        return texto == null || texto.length() <= max ? texto : texto.substring(0, max);
    }
}
