package ao.sos.hub.dao;

import ao.sos.hub.model.Versao;
import ao.sos.hub.util.Db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class VersaoDAO {

    private static final String SELECCIONAR =
            "SELECT id, sistema_id, numero, ficheiro, tamanho, sha256, notas, estado, validacao, script_sql, criado_em FROM versoes ";

    private static Versao mapear(ResultSet rs) throws SQLException {
        return new Versao(rs.getLong("id"), rs.getLong("sistema_id"), rs.getInt("numero"), rs.getString("ficheiro"),
                rs.getLong("tamanho"), rs.getString("sha256"), rs.getString("notas"), rs.getString("estado"),
                rs.getString("validacao"), rs.getString("script_sql"), rs.getObject("criado_em", LocalDateTime.class));
    }

    public int proximoNumero(long sistemaId) {
        return (int) Db.contar("SELECT COALESCE(MAX(numero), 0) + 1 FROM versoes WHERE sistema_id = ?", sistemaId);
    }

    public long criar(long sistemaId, int numero, String ficheiro, long tamanho, String sha256, String notas,
            String estado, String validacao, String scriptSql) {
        return Db.inserir("INSERT INTO versoes (sistema_id, numero, ficheiro, tamanho, sha256, notas, estado, validacao, script_sql) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                sistemaId, numero, ficheiro, tamanho, sha256, notas, estado, validacao, scriptSql);
    }

    public Optional<Versao> porId(long id) {
        return Db.um(SELECCIONAR + "WHERE id = ?", VersaoDAO::mapear, id);
    }

    public List<Versao> doSistema(long sistemaId) {
        return Db.listar(SELECCIONAR + "WHERE sistema_id = ? ORDER BY numero DESC", VersaoDAO::mapear, sistemaId);
    }

    public Optional<Versao> activa(long sistemaId) {
        return Db.um(SELECCIONAR + "WHERE sistema_id = ? AND estado = 'ACTIVA' ORDER BY numero DESC LIMIT 1",
                VersaoDAO::mapear, sistemaId);
    }

    public void definirEstado(long id, String estado) {
        Db.executar("UPDATE versoes SET estado = ? WHERE id = ?", estado, id);
    }

    public void substituirActivas(long sistemaId, long excepto) {
        Db.executar("UPDATE versoes SET estado = 'SUBSTITUIDA' WHERE sistema_id = ? AND estado = 'ACTIVA' AND id <> ?",
                sistemaId, excepto);
    }

    public long contarPorAprovar() {
        return Db.contar("SELECT COUNT(*) FROM versoes WHERE estado = 'VALIDADA'");
    }
}
