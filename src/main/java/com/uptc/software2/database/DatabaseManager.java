package com.uptc.software2.database;

import java.sql.*;

/**
 * Gestor de base de datos H2
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:h2:./data/shiro_app;AUTO_SERVER=TRUE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.h2.Driver");
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            initializeTables();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener conexión", e);
        }
        return connection;
    }

    private void initializeTables() {
        try (Statement stmt = connection.createStatement()) {

            // Tabla de Productos
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS products (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            description TEXT,
                            price DECIMAL(10,2) NOT NULL,
                            stock INTEGER NOT NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                        )
                    """);

            // Tabla de Usuarios (para Shiro)
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS users (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(100) NOT NULL UNIQUE,
                            password VARCHAR(255) NOT NULL,
                            email VARCHAR(255) NOT NULL,
                            active BOOLEAN DEFAULT TRUE,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                        )
                    """);

            // Tabla de Roles
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS roles (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            role_name VARCHAR(100) NOT NULL UNIQUE,
                            description TEXT
                        )
                    """);

            // Tabla de relación Usuario-Roles
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS user_roles (
                            user_id BIGINT NOT NULL,
                            role_name VARCHAR(100) NOT NULL,
                            PRIMARY KEY (user_id, role_name),
                            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                            FOREIGN KEY (role_name) REFERENCES roles(role_name) ON DELETE CASCADE
                        )
                    """);

            // Tabla de Permisos
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS permissions (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            permission_name VARCHAR(100) NOT NULL UNIQUE,
                            description TEXT
                        )
                    """);

            // Tabla de relación Rol-Permisos
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS role_permissions (
                            role_name VARCHAR(100) NOT NULL,
                            permission_name VARCHAR(100) NOT NULL,
                            PRIMARY KEY (role_name, permission_name),
                            FOREIGN KEY (role_name) REFERENCES roles(role_name) ON DELETE CASCADE,
                            FOREIGN KEY (permission_name) REFERENCES permissions(permission_name) ON DELETE CASCADE
                        )
                    """);

            // Insertar roles y permisos iniciales
            insertInitialRolesAndPermissions();

            System.out.println("✓ Base de datos inicializada correctamente");

        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar tablas", e);
        }
    }

    private void insertInitialRolesAndPermissions() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            // Insertar roles (3 roles mínimo) - usando MERGE INTO para H2
            stmt.execute(
                    "MERGE INTO roles (role_name, description) KEY(role_name) VALUES ('ADMIN', 'Administrador con acceso total')");
            stmt.execute(
                    "MERGE INTO roles (role_name, description) KEY(role_name) VALUES ('MANAGER', 'Gestor de productos')");
            stmt.execute(
                    "MERGE INTO roles (role_name, description) KEY(role_name) VALUES ('USER', 'Usuario básico con acceso limitado')");

            // Insertar permisos (6 permisos mínimo)
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('product:create', 'Crear productos')");
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('product:read', 'Leer productos')");
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('product:update', 'Actualizar productos')");
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('product:delete', 'Eliminar productos')");
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('user:manage', 'Gestionar usuarios')");
            stmt.execute(
                    "MERGE INTO permissions (permission_name, description) KEY(permission_name) VALUES ('report:view', 'Ver reportes')");

            // Asignar permisos a roles
            // ADMIN - todos los permisos
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'product:create')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'product:read')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'product:update')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'product:delete')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'user:manage')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('ADMIN', 'report:view')");

            // MANAGER - gestión de productos y reportes
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('MANAGER', 'product:create')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('MANAGER', 'product:read')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('MANAGER', 'product:update')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('MANAGER', 'product:delete')");
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('MANAGER', 'report:view')");

            // USER - solo lectura
            stmt.execute(
                    "MERGE INTO role_permissions (role_name, permission_name) KEY(role_name, permission_name) VALUES ('USER', 'product:read')");
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
