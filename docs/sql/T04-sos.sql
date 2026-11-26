-- T04: base de dados da plataforma e contas de acesso (login).
-- Correr uma vez:  mysql -u root -p < docs/sql/T04-sos.sql
-- Depois arrancar o Tomcat com SOS_AUTH_FONTE=bd e SOS_DB_PASSWORD=<password do utilizador MySQL>.
-- Só há hashes PBKDF2 aqui; as passwords em texto são entregues ao aluno fora do repositório.

CREATE DATABASE IF NOT EXISTS sos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sos;

CREATE TABLE IF NOT EXISTS utilizadores (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome             VARCHAR(120) NOT NULL,
    numero_estudante VARCHAR(20)  NOT NULL UNIQUE,
    email            VARCHAR(160) NOT NULL UNIQUE,
    password_hash    VARCHAR(200) NOT NULL,
    papel            ENUM('ADMIN', 'AUTOR') NOT NULL DEFAULT 'AUTOR',
    activo           BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO utilizadores (nome, numero_estudante, email, password_hash, papel, activo) VALUES
    ('Adriano Tchiloya', '2024001', 'adriano.tchiloya@isptec.co.ao',
     'pbkdf2$120000$QwwmNdR5OzFRSgGNBd6I3Q==$BmTSvrIeRKi6qdoMPl3H3+J/vhd5Q/y8TtyryxJHH3c=', 'ADMIN', TRUE),
    ('Colega Biblioteca', '2024045', 'biblioteca.autor@isptec.co.ao',
     'pbkdf2$120000$HblXmWhdsTgiR1lGiAJ91w==$hbaanBperWg7kJn6XVj4rD9CTGfO7e8a5LCiydK2sjI=', 'AUTOR', TRUE),
    ('Colega Farmacia', '2024089', 'farmacia.autor@isptec.co.ao',
     'pbkdf2$120000$Gc7YqUkZNVT4TnmIFtlRBA==$epvmtGxozmbQlm9ORnH/N68FWbB4W6QOKsPvFei0Ob0=', 'AUTOR', FALSE)
ON DUPLICATE KEY UPDATE nome = VALUES(nome);
