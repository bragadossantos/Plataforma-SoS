package ao.sos.hub.infra;

import ao.sos.hub.model.Permissao;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/** Cria as tabelas que faltarem e, numa BD vazia, as contas de demonstração. */
public final class Esquema {

    private static final Logger LOG = Logger.getLogger(Esquema.class.getName());

    // Só os hashes PBKDF2 estão aqui; as passwords em texto foram entregues ao aluno fora do repositório.
    private static final String HASH_ADMIN =
            "pbkdf2$120000$QwwmNdR5OzFRSgGNBd6I3Q==$BmTSvrIeRKi6qdoMPl3H3+J/vhd5Q/y8TtyryxJHH3c=";
    private static final String HASH_BIBLIOTECA =
            "pbkdf2$120000$HblXmWhdsTgiR1lGiAJ91w==$hbaanBperWg7kJn6XVj4rD9CTGfO7e8a5LCiydK2sjI=";
    private static final String HASH_FARMACIA =
            "pbkdf2$120000$Gc7YqUkZNVT4TnmIFtlRBA==$epvmtGxozmbQlm9ORnH/N68FWbB4W6QOKsPvFei0Ob0=";

    private Esquema() {
    }

    public static void iniciar() {
        criarTabelas();
        migrarPerfis();
        if (Db.contar("SELECT COUNT(*) FROM utilizadores") == 0) {
            Db.executar("INSERT INTO utilizadores (nome, numero_estudante, email, password_hash, papel, estado) VALUES (?, ?, ?, ?, ?, ?)",
                    "Adriano Tchiloya", "2024001", "adriano.tchiloya@isptec.co.ao", HASH_ADMIN, "ADMIN", "ACTIVO");
            Db.executar("INSERT INTO utilizadores (nome, numero_estudante, email, password_hash, papel, estado) VALUES (?, ?, ?, ?, ?, ?)",
                    "Colega Biblioteca", "2024045", "biblioteca.autor@isptec.co.ao", HASH_BIBLIOTECA, "AUTOR", "ACTIVO");
            Db.executar("INSERT INTO utilizadores (nome, numero_estudante, email, password_hash, papel, estado) VALUES (?, ?, ?, ?, ?, ?)",
                    "Colega Farmacia", "2024089", "farmacia.autor@isptec.co.ao", HASH_FARMACIA, "AUTOR", "PENDENTE");
            LOG.info("BD vazia: criadas as contas de demonstração.");
        }
    }

    /**
     * Garante os perfis base e as suas permissões, e liga utilizadores.papel a perfis.codigo. É idempotente:
     * serve para uma BD nova e para uma BD criada antes de existirem perfis (onde papel era um ENUM).
     */
    private static void migrarPerfis() {
        if (Db.contar("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'utilizadores' AND COLUMN_NAME = 'papel' AND DATA_TYPE = 'enum'") > 0) {
            Db.executar("ALTER TABLE utilizadores MODIFY papel VARCHAR(30) NOT NULL DEFAULT 'AUTOR'");
        }
        Db.executar("INSERT IGNORE INTO perfis (codigo, nome, descricao, sistema) VALUES ('ADMIN', 'Administrador', 'Acesso total à plataforma.', TRUE)");
        // O AUTOR só recebe a permissão inicial quando é criado; depois o administrador pode alterá-la.
        int autorNovo = Db.executar("INSERT IGNORE INTO perfis (codigo, nome, descricao, sistema) VALUES ('AUTOR', 'Autor', 'Submete e acompanha os seus sistemas.', TRUE)");
        if (autorNovo > 0) {
            Db.executar("INSERT IGNORE INTO perfil_permissoes (perfil, permissao) VALUES ('AUTOR', ?)", Permissao.SISTEMAS_SUBMETER.name());
        }
        for (Permissao permissao : Permissao.values()) {
            Db.executar("INSERT IGNORE INTO perfil_permissoes (perfil, permissao) VALUES ('ADMIN', ?)", permissao.name());
        }
        if (Db.contar("SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'utilizadores' AND CONSTRAINT_NAME = 'fk_utilizador_perfil'") == 0) {
            Db.executar("ALTER TABLE utilizadores ADD CONSTRAINT fk_utilizador_perfil FOREIGN KEY (papel) REFERENCES perfis (codigo)");
        }
    }

    private static void criarTabelas() {
        String script;
        try (InputStream in = Esquema.class.getResourceAsStream("/db/schema.sql")) {
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException | NullPointerException e) {
            throw new ErroPlataforma("Falta o ficheiro db/schema.sql", e);
        }
        try (Connection ligacao = Db.ligar(); Statement st = ligacao.createStatement()) {
            for (String instrucao : script.split(";\\s*\\r?\\n")) {
                String limpa = instrucao.replaceAll("(?m)^\\s*--.*$", "").trim();
                if (!limpa.isEmpty()) {
                    st.execute(limpa);
                }
            }
        } catch (SQLException e) {
            throw new ErroPlataforma("Não foi possível criar as tabelas.", e);
        }
    }
}
