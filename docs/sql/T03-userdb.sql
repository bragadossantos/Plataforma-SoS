-- T03: base de dados usada pelas páginas JSP do professor (user-list.jsp / user-form.jsp).
-- Correr uma vez:  mysql -u root -p < docs/sql/T03-userdb.sql

CREATE DATABASE IF NOT EXISTS userdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE userdb;

CREATE TABLE IF NOT EXISTS users (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(120) NOT NULL,
    email   VARCHAR(220),
    country VARCHAR(120)
);

INSERT INTO users (name, email, country) VALUES
    ('Adriano Tchiloya', 'adriano.tchiloya@isptec.co.ao', 'Angola'),
    ('Maria Fernandes', 'maria.fernandes@isptec.co.ao', 'Angola'),
    ('Paulo Quintas', 'paulo.quintas@isptec.co.ao', 'Moçambique');
