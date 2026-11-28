-- Execute somente em uma cópia/backup antes de iniciar a API atualizada.
-- MySQL 8: conferir SHOW CREATE TABLE user_entity e comments; UUID BINARY(16) presumido.
-- Não execute novamente se o Hibernate já criou as colunas/tabelas.
ALTER TABLE user_entity ADD COLUMN google_id VARCHAR(255) NULL UNIQUE,
 ADD COLUMN session_version BIGINT NOT NULL DEFAULT 0;
CREATE TABLE comment_photos (
 id BINARY(16) PRIMARY KEY,
 photo_url VARCHAR(255) NOT NULL,
 upload_id VARCHAR(80) NULL,
 comment_id BINARY(16) NOT NULL,
 CONSTRAINT fk_comment_photos_comment FOREIGN KEY (comment_id) REFERENCES comments(comments_id)
);
CREATE TABLE password_reset_token (
 user_id BINARY(16) PRIMARY KEY,
 code_hash VARCHAR(255) NOT NULL,
 token_hash VARCHAR(255) NULL UNIQUE,
 expires_at DATETIME(6), requested_at DATETIME(6), attempts INT NOT NULL
);
