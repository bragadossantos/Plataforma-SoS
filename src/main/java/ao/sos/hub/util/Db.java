package ao.sos.hub.util;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pequeno utilitário JDBC. Continua a usar sempre PreparedStatement (os valores nunca são
 * concatenados no SQL) e fecha tudo com try-with-resources; evita só repetir o mesmo código em cada DAO.
 */
public final class Db {

    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Db() {
    }

    // Em produção o Tomcat pode fornecer o DataSource (java:comp/env/jdbc/sos, ver INSTALACAO-E-DEPLOY.md).
    // Se não existir, usa-se a configuração local (sos.properties / variáveis de ambiente).
    private static final DataSource FONTE_JNDI = procurarFonteJndi();

    private static DataSource procurarFonteJndi() {
        try {
            return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/sos");
        } catch (NamingException | RuntimeException e) {
            return null;
        }
    }

    public static Connection ligar() {
        if (FONTE_JNDI != null) {
            try {
                return FONTE_JNDI.getConnection();
            } catch (SQLException e) {
                throw new ErroPlataforma("Não foi possível ligar à base de dados.", e);
            }
        }
        return ligar(Config.obter("db.url",
                "jdbc:mysql://localhost:3306/sos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Luanda"),
                Config.obter("db.user", "sos_app"), Config.obter("db.password", ""));
    }

    public static Connection ligar(String url, String utilizador, String password) {
        try {
            return DriverManager.getConnection(url, utilizador, password);
        } catch (SQLException e) {
            throw new ErroPlataforma("Não foi possível ligar à base de dados.", e);
        }
    }

    public static <T> List<T> listar(String sql, Mapeador<T> mapeador, Object... parametros) {
        try (Connection ligacao = ligar(); PreparedStatement ps = preparar(ligacao, sql, parametros);
                ResultSet rs = ps.executeQuery()) {
            List<T> linhas = new ArrayList<>();
            while (rs.next()) {
                linhas.add(mapeador.mapear(rs));
            }
            return linhas;
        } catch (SQLException e) {
            throw new ErroPlataforma("Erro ao consultar a base de dados.", e);
        }
    }

    public static <T> Optional<T> um(String sql, Mapeador<T> mapeador, Object... parametros) {
        return listar(sql, mapeador, parametros).stream().findFirst();
    }

    public static long contar(String sql, Object... parametros) {
        return um(sql, rs -> rs.getLong(1), parametros).orElse(0L);
    }

    public static int executar(String sql, Object... parametros) {
        try (Connection ligacao = ligar(); PreparedStatement ps = preparar(ligacao, sql, parametros)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErroPlataforma("Erro ao gravar na base de dados.", e);
        }
    }

    /** Executa um INSERT e devolve o id gerado. */
    public static long inserir(String sql, Object... parametros) {
        try (Connection ligacao = ligar();
                PreparedStatement ps = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ligarParametros(ps, parametros);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                return chaves.next() ? chaves.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new ErroPlataforma("Erro ao gravar na base de dados.", e);
        }
    }

    private static PreparedStatement preparar(Connection ligacao, String sql, Object[] parametros) throws SQLException {
        PreparedStatement ps = ligacao.prepareStatement(sql);
        ligarParametros(ps, parametros);
        return ps;
    }

    private static void ligarParametros(PreparedStatement ps, Object[] parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            ps.setObject(i + 1, parametros[i]);
        }
    }

    /** Diz se a excepção é uma violação de chave única (ex.: email ou slug repetido). */
    public static boolean eDuplicado(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql && sql.getErrorCode() == 1062) {
                return true;
            }
        }
        return false;
    }
}
