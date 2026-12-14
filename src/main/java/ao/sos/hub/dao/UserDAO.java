package ao.sos.hub.dao;

import ao.sos.hub.model.UserDTO;
import ao.sos.hub.util.Db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela utilizadores (MySQL). Todos os métodos usam PreparedStatement através de {@link Db}. */
public class UserDAO {

    private static final String COLUNAS =
            "id, nome, numero_estudante, email, password_hash, papel, estado, criado_em";

    private static UserDTO mapear(ResultSet rs) throws SQLException {
        UserDTO u = new UserDTO();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setNumeroEstudante(rs.getString("numero_estudante"));
        u.setEmail(rs.getString("email"));
        u.setSenha(rs.getString("password_hash"));
        u.setPapel(rs.getString("papel"));
        u.setEstado(rs.getString("estado"));
        u.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        return u;
    }

    /** Procura a conta para o login, por email (sem distinguir maiúsculas) ou nº de estudante. */
    public Optional<UserDTO> procurarPorIdentificador(String identificador) {
        return Db.um("SELECT " + COLUNAS + " FROM utilizadores WHERE email = ? OR numero_estudante = ?",
                UserDAO::mapear, identificador, identificador);
    }

    public Optional<UserDTO> procurarPorId(long id) {
        return Db.um("SELECT " + COLUNAS + " FROM utilizadores WHERE id = ?", UserDAO::mapear, id);
    }

    public List<UserDTO> listar() {
        return Db.listar("SELECT " + COLUNAS + " FROM utilizadores ORDER BY FIELD(estado, 'PENDENTE', 'ACTIVO', 'BLOQUEADO'), nome",
                UserDAO::mapear);
    }

    public long contarPorEstado(String estado) {
        return Db.contar("SELECT COUNT(*) FROM utilizadores WHERE estado = ?", estado);
    }

    /** Insere a conta e devolve o id. A password já vem em hash. Lança ErroPlataforma se o email ou nº já existirem. */
    public long inserir(UserDTO utilizador) {
        return Db.inserir("INSERT INTO utilizadores (nome, numero_estudante, email, password_hash, papel, estado) VALUES (?, ?, ?, ?, ?, ?)",
                utilizador.getNome(), utilizador.getNumeroEstudante(), utilizador.getEmail().toLowerCase(),
                utilizador.getSenha(), utilizador.getPapel(), utilizador.getEstado());
    }

    public boolean definirEstado(long id, String estado) {
        return Db.executar("UPDATE utilizadores SET estado = ? WHERE id = ?", estado, id) > 0;
    }

    public boolean definirPassword(long id, String hash) {
        return Db.executar("UPDATE utilizadores SET password_hash = ? WHERE id = ?", hash, id) > 0;
    }

    public boolean existeEmailOuNumero(String email, String numeroEstudante) {
        return Db.contar("SELECT COUNT(*) FROM utilizadores WHERE email = ? OR numero_estudante = ?",
                email.toLowerCase(), numeroEstudante) > 0;
    }

    /** Pesquisa para a gestão de utilizadores: texto (nome, email ou nº), estado e perfil são opcionais. */
    public List<UserDTO> pesquisar(String texto, String estado, String perfil) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUNAS + " FROM utilizadores WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (nome LIKE ? OR email LIKE ? OR numero_estudante LIKE ?) ");
            String padrao = "%" + texto.trim() + "%";
            parametros.add(padrao);
            parametros.add(padrao);
            parametros.add(padrao);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append("AND estado = ? ");
            parametros.add(estado);
        }
        if (perfil != null && !perfil.isBlank()) {
            sql.append("AND papel = ? ");
            parametros.add(perfil);
        }
        sql.append("ORDER BY FIELD(estado, 'PENDENTE', 'ACTIVO', 'BLOQUEADO'), nome");
        return Db.listar(sql.toString(), UserDAO::mapear, parametros.toArray());
    }

    public void actualizarDados(long id, String nome, String numeroEstudante, String email, String perfil) {
        Db.executar("UPDATE utilizadores SET nome = ?, numero_estudante = ?, email = ?, papel = ? WHERE id = ?",
                nome, numeroEstudante, email.toLowerCase(), perfil, id);
    }

    public void apagar(long id) {
        Db.executar("DELETE FROM utilizadores WHERE id = ?", id);
    }

    /** Quantos administradores activos existem (a plataforma nunca pode ficar sem nenhum). */
    public long contarAdministradoresActivos() {
        return Db.contar("SELECT COUNT(*) FROM utilizadores WHERE papel = 'ADMIN' AND estado = 'ACTIVO'");
    }

    public boolean existeOutroComEmailOuNumero(long id, String email, String numeroEstudante) {
        return Db.contar("SELECT COUNT(*) FROM utilizadores WHERE id <> ? AND (email = ? OR numero_estudante = ?)",
                id, email.toLowerCase(), numeroEstudante) > 0;
    }

    public long contarSistemasDoAutor(long id) {
        return Db.contar("SELECT COUNT(*) FROM sistemas WHERE autor_id = ?", id);
    }
}
