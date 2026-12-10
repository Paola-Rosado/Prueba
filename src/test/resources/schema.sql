-- Esquema completo de la base de datos exclusiva para pruebas de integración
-- Corresponde con la entidad com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario
-- y las consultas SQL de DAOUsuarioMySQL.

CREATE DATABASE IF NOT EXISTS calidad2026_test
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE calidad2026_test;

DROP TABLE IF EXISTS Usuario;

CREATE TABLE Usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
