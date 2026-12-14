package ao.sos.hub.dao;

import ao.sos.hub.model.Sistema;
import ao.sos.hub.util.Db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SistemaDAO {

    private static final String SELECCIONAR =
            "SELECT s.id, s.slug, s.nome, s.descricao, s.categoria, s.tipo, s.url_externa, s.demo_credenciais, s.autores, "
            + "s.estado, s.motivo, s.autor_id, u.nome AS autor_nome, s.saude, s.latencia_ms, s.verificado_em, s.criado_em "
            + "FROM sistemas s JOIN utilizadores u ON u.id = s.autor_id ";

    private static Sistema mapear(ResultSet rs) throws SQLException {
        int latencia = rs.getInt("latencia_ms");
        // wasNull() só vale logo a seguir à leitura da coluna; depois de outras leituras já não diz nada.
        Integer latenciaMs = rs.wasNull() ? null : latencia;
        return new Sistema(rs.getLong("id"), rs.getString("slug"), rs.getString("nome"), rs.getString("descricao"),
                rs.getString("categoria"), rs.getString("tipo"), rs.getString("url_externa"),
                rs.getString("demo_credenciais"), rs.getString("autores"), rs.getString("estado"),
                rs.getString("motivo"), rs.getLong("autor_id"), rs.getString("autor_nome"), rs.getString("saude"),
                latenciaMs, rs.getObject("verificado_em", LocalDateTime.class),
                rs.getObject("criado_em", LocalDateTime.class));
    }

    public long criar(String slug, String nome, String descricao, String categoria, String tipo, String urlExterna,
            String demoCredenciais, String autores, long autorId) {
        return Db.inserir("INSERT INTO sistemas (slug, nome, descricao, categoria, tipo, url_externa, demo_credenciais, autores, autor_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                slug, nome, descricao, categoria, tipo, urlExterna, demoCredenciais, autores, autorId);
    }

    public Optional<Sistema> porId(long id) {
        return Db.um(SELECCIONAR + "WHERE s.id = ?", SistemaDAO::mapear, id);
    }

    public Optional<Sistema> porSlug(String slug) {
        return Db.um(SELECCIONAR + "WHERE s.slug = ?", SistemaDAO::mapear, slug);
    }

    public boolean slugExiste(String slug) {
        return Db.contar("SELECT COUNT(*) FROM sistemas WHERE slug = ?", slug) > 0;
    }

    /** Sistemas visíveis no portal (activos ou parados), com pesquisa por texto e filtro por categoria. */
    public List<Sistema> publicos(String texto, String categoria) {
        StringBuilder sql = new StringBuilder(SELECCIONAR + "WHERE s.estado IN ('ACTIVA', 'PARADA') ");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (s.nome LIKE ? OR s.descricao LIKE ? OR s.autores LIKE ?) ");
            String padrao = "%" + texto.trim() + "%";
            parametros.add(padrao);
            parametros.add(padrao);
            parametros.add(padrao);
        }
        if (categoria != null && !categoria.isBlank()) {
            sql.append("AND s.categoria = ? ");
            parametros.add(categoria);
        }
        sql.append("ORDER BY s.nome");
        return Db.listar(sql.toString(), SistemaDAO::mapear, parametros.toArray());
    }

    public List<String> categoriasPublicas() {
        return Db.listar("SELECT DISTINCT categoria FROM sistemas WHERE estado IN ('ACTIVA', 'PARADA') ORDER BY categoria",
                rs -> rs.getString(1));
    }

    public List<Sistema> doAutor(long autorId) {
        return Db.listar(SELECCIONAR + "WHERE s.autor_id = ? AND s.estado <> 'REMOVIDA' ORDER BY s.criado_em DESC",
                SistemaDAO::mapear, autorId);
    }

    public List<Sistema> todos() {
        return Db.listar(SELECCIONAR + "ORDER BY FIELD(s.estado, 'VALIDADA', 'SUBMETIDA', 'ACTIVA', 'PARADA', 'FALHOU', 'REJEITADA', 'REMOVIDA'), s.nome",
                SistemaDAO::mapear);
    }

    public List<Sistema> activos() {
        return Db.listar(SELECCIONAR + "WHERE s.estado = 'ACTIVA'", SistemaDAO::mapear);
    }

    public void definirEstado(long id, String estado, String motivo) {
        Db.executar("UPDATE sistemas SET estado = ?, motivo = ? WHERE id = ?", estado, motivo, id);
    }

    public void registarSaude(long id, String saude, Integer latenciaMs) {
        Db.executar("UPDATE sistemas SET saude = ?, latencia_ms = ?, verificado_em = NOW() WHERE id = ?",
                saude, latenciaMs, id);
    }

    public void limparSaude(long id) {
        Db.executar("UPDATE sistemas SET saude = 'DESCONHECIDO', latencia_ms = NULL, verificado_em = NULL WHERE id = ?", id);
    }

    public long contarPorEstado(String estado) {
        return Db.contar("SELECT COUNT(*) FROM sistemas WHERE estado = ?", estado);
    }

    public long contarSaude(String saude) {
        return Db.contar("SELECT COUNT(*) FROM sistemas WHERE estado = 'ACTIVA' AND saude = ?", saude);
    }

    public void registarVerificacao(long sistemaId, String estado, Integer latenciaMs, Integer http) {
        Db.executar("INSERT INTO verificacoes (sistema_id, estado, latencia_ms, http) VALUES (?, ?, ?, ?)",
                sistemaId, estado, latenciaMs, http);
        // Guarda só as últimas verificações de cada sistema, para a tabela não crescer sem fim.
        Db.executar("DELETE FROM verificacoes WHERE sistema_id = ? AND quando < NOW() - INTERVAL 2 DAY", sistemaId);
    }

    /**
     * Consulta de processos: pesquisa por texto e filtro por estado. Com autorId só devolve os desse autor
     * (e esconde os removidos, a não ser que se peça esse estado); sem autorId devolve todos.
     */
    public List<Sistema> pesquisar(String texto, String estado, Long autorId) {
        StringBuilder sql = new StringBuilder(SELECCIONAR + "WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (s.nome LIKE ? OR s.slug LIKE ? OR s.autores LIKE ?) ");
            String padrao = "%" + texto.trim() + "%";
            parametros.add(padrao);
            parametros.add(padrao);
            parametros.add(padrao);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append("AND s.estado = ? ");
            parametros.add(estado);
        } else if (autorId != null) {
            sql.append("AND s.estado <> 'REMOVIDA' ");
        }
        if (autorId != null) {
            sql.append("AND s.autor_id = ? ");
            parametros.add(autorId);
        }
        sql.append("ORDER BY FIELD(s.estado, 'VALIDADA', 'SUBMETIDA', 'ACTIVA', 'PARADA', 'FALHOU', 'REJEITADA', 'REMOVIDA'), s.nome");
        return Db.listar(sql.toString(), SistemaDAO::mapear, parametros.toArray());
    }

    public void actualizarDados(long id, String nome, String descricao, String categoria, String urlExterna,
            String demoCredenciais, String autores) {
        Db.executar("UPDATE sistemas SET nome = ?, descricao = ?, categoria = ?, url_externa = ?, demo_credenciais = ?, autores = ? WHERE id = ?",
                nome, descricao, categoria, urlExterna, demoCredenciais, autores, id);
    }
}
