package ao.sos.hub.service;

import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.infra.ValidadorWar;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.Versao;
import ao.sos.hub.util.Config;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * RF26: cria a base sos_<slug> e um utilizador MySQL que só tem acesso a ela, e corre nela o script .sql
 * do autor. O script corre com esse utilizador limitado (não com o administrador do MySQL), por isso
 * não consegue tocar noutras bases. Precisa de db.admin.url / db.admin.user / db.admin.password.
 */
public class BaseDadosColegaService {

    public record Credenciais(String baseDados, String utilizador, String password, String urlJdbc, String aviso) {
    }

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final VersaoDAO versoes = new VersaoDAO();

    public Credenciais criar(Sistema sistema) {
        String urlAdmin = Config.obter("db.admin.url", "");
        if (urlAdmin.isEmpty() || Config.obter("db.admin.password", "").isEmpty()) {
            throw new ErroNegocio("Falta configurar db.admin.url, db.admin.user e db.admin.password (ver README).");
        }
        // O slug já foi validado ([a-z][a-z0-9-]{2,30}); só assim é seguro usá-lo em DDL.
        if (sistema.isExterno() || !ValidadorWar.slugValido(sistema.getSlug())) {
            throw new ErroNegocio("Este sistema não pode ter base de dados criada pela plataforma.");
        }
        String baseDados = "sos_" + sistema.getSlug().replace('-', '_');
        String utilizador = sistema.getSlug();
        String password = nova();

        try (Connection admin = Db.ligar(urlAdmin, Config.obter("db.admin.user", "root"), Config.obter("db.admin.password", ""));
                Statement st = admin.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + baseDados + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            for (String host : new String[] {"localhost", "127.0.0.1"}) {
                st.execute("CREATE USER IF NOT EXISTS '" + utilizador + "'@'" + host + "' IDENTIFIED BY '" + password + "'");
                st.execute("ALTER USER '" + utilizador + "'@'" + host + "' IDENTIFIED BY '" + password + "'");
                st.execute("GRANT ALL PRIVILEGES ON `" + baseDados + "`.* TO '" + utilizador + "'@'" + host + "'");
            }
        } catch (SQLException e) {
            throw new ErroPlataforma("Não foi possível criar a base de dados: " + e.getMessage(), e);
        }

        String urlColega = urlAdmin.replace("/?", "/" + baseDados + "?");
        String aviso = versoes.doSistema(sistema.getId()).stream().filter(v -> v.getScriptSql() != null).findFirst()
                .map(v -> correrScript(v, urlColega, utilizador, password))
                .orElse("Não há script .sql submetido: a base foi criada vazia.");
        return new Credenciais(baseDados, utilizador, password, urlColega, aviso);
    }

    private String correrScript(Versao versao, String url, String utilizador, String password) {
        try {
            String script = Files.readString(Path.of(versao.getScriptSql()), StandardCharsets.UTF_8);
            int executadas = 0;
            try (Connection ligacao = Db.ligar(url, utilizador, password); Statement st = ligacao.createStatement()) {
                for (String instrucao : script.split(";\\s*\\r?\\n|;\\s*$")) {
                    String limpa = instrucao.replaceAll("(?m)^\\s*--.*$", "").trim();
                    if (!limpa.isEmpty()) {
                        st.execute(limpa);
                        executadas++;
                    }
                }
            }
            return "Script da versão " + versao.getNumero() + " executado (" + executadas + " instruções).";
        } catch (IOException e) {
            return "Não foi possível ler o script .sql guardado.";
        } catch (SQLException | ErroPlataforma e) {
            return "A base foi criada, mas o script falhou: " + e.getMessage();
        }
    }

    private static String nova() {
        StringBuilder senha = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            senha.append(ALFABETO.charAt(ALEATORIO.nextInt(ALFABETO.length())));
        }
        return senha.toString();
    }
}
