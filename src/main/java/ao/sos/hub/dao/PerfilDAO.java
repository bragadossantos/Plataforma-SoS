package ao.sos.hub.dao;

import ao.sos.hub.model.Perfil;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class PerfilDAO {

    private static final String SELECCIONAR =
            "SELECT p.codigo, p.nome, p.descricao, p.sistema, "
            + "(SELECT COUNT(*) FROM utilizadores u WHERE u.papel = p.codigo) AS total FROM perfis p ";

    public List<Perfil> listar() {
        Map<String, Set<String>> permissoes = todasAsPermissoes();
        return Db.listar(SELECCIONAR + "ORDER BY p.sistema DESC, p.nome", rs -> mapear(rs, permissoes));
    }

    public Optional<Perfil> porCodigo(String codigo) {
        Map<String, Set<String>> permissoes = todasAsPermissoes();
        return Db.um(SELECCIONAR + "WHERE p.codigo = ?", rs -> mapear(rs, permissoes), codigo);
    }

    public boolean existe(String codigo) {
        return Db.contar("SELECT COUNT(*) FROM perfis WHERE codigo = ?", codigo) > 0;
    }

    /** As permissões de um perfil. O ADMIN tem sempre todas, mesmo que a tabela esteja incompleta. */
    public Set<String> permissoesDe(String codigo) {
        Set<String> resultado = new HashSet<>();
        if ("ADMIN".equals(codigo)) {
            for (Permissao p : Permissao.values()) {
                resultado.add(p.name());
            }
            return resultado;
        }
        resultado.addAll(Db.listar("SELECT permissao FROM perfil_permissoes WHERE perfil = ?", rs -> rs.getString(1), codigo));
        return resultado;
    }

    public void criar(String codigo, String nome, String descricao) {
        Db.executar("INSERT INTO perfis (codigo, nome, descricao, sistema) VALUES (?, ?, ?, FALSE)", codigo, nome, descricao);
    }

    public void actualizar(String codigo, String nome, String descricao) {
        Db.executar("UPDATE perfis SET nome = ?, descricao = ? WHERE codigo = ?", nome, descricao, codigo);
    }

    public void apagar(String codigo) {
        Db.executar("DELETE FROM perfis WHERE codigo = ?", codigo);
    }

    /** Troca todas as permissões do perfil de uma vez (numa transacção: ou fica tudo ou fica como estava). */
    public void definirPermissoes(String codigo, Collection<String> permissoes) {
        try (Connection ligacao = Db.ligar()) {
            ligacao.setAutoCommit(false);
            try (PreparedStatement apagar = ligacao.prepareStatement("DELETE FROM perfil_permissoes WHERE perfil = ?");
                    PreparedStatement inserir = ligacao.prepareStatement("INSERT INTO perfil_permissoes (perfil, permissao) VALUES (?, ?)")) {
                apagar.setString(1, codigo);
                apagar.executeUpdate();
                for (String permissao : permissoes) {
                    inserir.setString(1, codigo);
                    inserir.setString(2, permissao);
                    inserir.executeUpdate();
                }
                ligacao.commit();
            } catch (SQLException e) {
                ligacao.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErroPlataforma("Não foi possível gravar as permissões.", e);
        }
    }

    private Map<String, Set<String>> todasAsPermissoes() {
        Map<String, Set<String>> mapa = new HashMap<>();
        Db.listar("SELECT perfil, permissao FROM perfil_permissoes", rs -> {
            mapa.computeIfAbsent(rs.getString(1), k -> new HashSet<>()).add(rs.getString(2));
            return null;
        });
        Set<String> todas = new HashSet<>();
        for (Permissao p : Permissao.values()) {
            todas.add(p.name());
        }
        mapa.put("ADMIN", todas);
        return mapa;
    }

    private static Perfil mapear(java.sql.ResultSet rs, Map<String, Set<String>> permissoes) throws SQLException {
        String codigo = rs.getString("codigo");
        return new Perfil(codigo, rs.getString("nome"), rs.getString("descricao"), rs.getBoolean("sistema"),
                permissoes.getOrDefault(codigo, new HashSet<>()), rs.getLong("total"));
    }
}
