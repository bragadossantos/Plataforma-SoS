-- Esquema da Plataforma SoS (MySQL 8). Corre no arranque da aplicação; é seguro repetir.

CREATE TABLE IF NOT EXISTS perfis (
    codigo     VARCHAR(30)  NOT NULL PRIMARY KEY,
    nome       VARCHAR(60)  NOT NULL,
    descricao  VARCHAR(200) NULL,
    sistema    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS perfil_permissoes (
    perfil     VARCHAR(30) NOT NULL,
    permissao  VARCHAR(40) NOT NULL,
    PRIMARY KEY (perfil, permissao),
    CONSTRAINT fk_pp_perfil FOREIGN KEY (perfil) REFERENCES perfis (codigo) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS utilizadores (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome             VARCHAR(120) NOT NULL,
    numero_estudante VARCHAR(20)  NOT NULL UNIQUE,
    email            VARCHAR(160) NOT NULL UNIQUE,
    password_hash    VARCHAR(200) NOT NULL,
    papel            VARCHAR(30) NOT NULL DEFAULT 'AUTOR',
    estado           ENUM('PENDENTE', 'ACTIVO', 'BLOQUEADO') NOT NULL DEFAULT 'PENDENTE',
    criado_em        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sistemas (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug             VARCHAR(31)  NOT NULL UNIQUE,
    nome             VARCHAR(120) NOT NULL,
    descricao        TEXT NOT NULL,
    categoria        VARCHAR(60)  NOT NULL DEFAULT 'Outros',
    tipo             ENUM('INTERNO', 'EXTERNO') NOT NULL DEFAULT 'INTERNO',
    url_externa      VARCHAR(300) NULL,
    demo_credenciais VARCHAR(300) NULL,
    autores          VARCHAR(300) NOT NULL,
    estado           ENUM('SUBMETIDA', 'VALIDADA', 'REJEITADA', 'ACTIVA', 'PARADA', 'FALHOU', 'REMOVIDA') NOT NULL DEFAULT 'SUBMETIDA',
    motivo           VARCHAR(500) NULL,
    autor_id         BIGINT NOT NULL,
    saude            ENUM('NO_AR', 'LENTO', 'EM_BAIXO', 'DESCONHECIDO') NOT NULL DEFAULT 'DESCONHECIDO',
    latencia_ms      INT NULL,
    verificado_em    DATETIME NULL,
    criado_em        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sistema_autor FOREIGN KEY (autor_id) REFERENCES utilizadores (id)
);

CREATE TABLE IF NOT EXISTS versoes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sistema_id  BIGINT NOT NULL,
    numero      INT NOT NULL,
    ficheiro    VARCHAR(400) NULL,
    tamanho     BIGINT NOT NULL DEFAULT 0,
    sha256      CHAR(64) NULL,
    notas       VARCHAR(500) NULL,
    estado      ENUM('SUBMETIDA', 'VALIDADA', 'REJEITADA', 'ACTIVA', 'SUBSTITUIDA', 'FALHOU') NOT NULL DEFAULT 'SUBMETIDA',
    validacao   TEXT NULL,
    script_sql  VARCHAR(400) NULL,
    criado_em   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_versao (sistema_id, numero),
    CONSTRAINT fk_versao_sistema FOREIGN KEY (sistema_id) REFERENCES sistemas (id)
);

CREATE TABLE IF NOT EXISTS verificacoes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sistema_id  BIGINT NOT NULL,
    quando      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado      ENUM('NO_AR', 'LENTO', 'EM_BAIXO') NOT NULL,
    latencia_ms INT NULL,
    http        INT NULL,
    INDEX ix_verificacao (sistema_id, quando),
    CONSTRAINT fk_verificacao_sistema FOREIGN KEY (sistema_id) REFERENCES sistemas (id)
);

CREATE TABLE IF NOT EXISTS auditoria (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilizador_id  BIGINT NULL,
    utilizador     VARCHAR(160) NULL,
    accao          VARCHAR(60)  NOT NULL,
    detalhe        VARCHAR(500) NULL,
    ip             VARCHAR(45)  NULL,
    quando         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX ix_auditoria (quando)
);

CREATE TABLE IF NOT EXISTS eventos_sistema (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sistema_id  BIGINT NOT NULL,
    quando      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    utilizador  VARCHAR(160) NULL,
    evento      VARCHAR(80)  NOT NULL,
    detalhe     VARCHAR(500) NULL,
    INDEX ix_evento (sistema_id, quando),
    CONSTRAINT fk_evento_sistema FOREIGN KEY (sistema_id) REFERENCES sistemas (id)
);
