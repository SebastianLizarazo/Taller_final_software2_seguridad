package com.uptc.software2.service;

import com.uptc.software2.database.DatabaseManager;
import com.uptc.software2.model.User;
import com.uptc.software2.security.PasswordHasher;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio para gestión de usuarios
 */
public class UserService {

    private final DatabaseManager dbManager;

    public UserService() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Registrar un nuevo usuario
     */
    public User register(String username, String plainPassword, String email, Set<String> roles) {
        // Hash de la contraseña con BCrypt fuerte
        String hashedPassword = PasswordHasher.hashPasswordStrong(plainPassword);

        String sql = "INSERT INTO users (username, password, email, active) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, email);
            pstmt.setBoolean(4, true);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Long userId = generatedKeys.getLong(1);

                        // Asignar roles
                        assignRolesToUser(userId, roles);

                        User user = new User(username, hashedPassword, email);
                        user.setId(userId);
                        user.setRoles(roles);

                        System.out.println("✓ Usuario registrado: " + username);
                        System.out.println("  Hash de contraseña generado con BCrypt (12 rondas)");

                        return user;
                    }
                }
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Unique")) {
                throw new RuntimeException("El usuario '" + username + "' ya existe", e);
            }
            throw new RuntimeException("Error al registrar usuario", e);
        }

        return null;
    }

    /**
     * Asignar roles a un usuario
     */
    private void assignRolesToUser(Long userId, Set<String> roles) throws SQLException {
        String sql = "INSERT INTO user_roles (user_id, role_name) VALUES (?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (String role : roles) {
                pstmt.setLong(1, userId);
                pstmt.setString(2, role);
                pstmt.executeUpdate();
            }
        }
    }

    /**
     * Buscar usuario por username
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setEmail(rs.getString("email"));
                    user.setActive(rs.getBoolean("active"));
                    user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                    // Cargar roles
                    user.setRoles(getUserRoles(user.getId()));

                    return user;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario", e);
        }

        return null;
    }

    /**
     * Obtener roles de un usuario
     */
    private Set<String> getUserRoles(Long userId) throws SQLException {
        Set<String> roles = new HashSet<>();
        String sql = "SELECT role_name FROM user_roles WHERE user_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getString("role_name"));
                }
            }
        }

        return roles;
    }

    /**
     * Listar todos los usuarios
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";

        try (Connection conn = dbManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setActive(rs.getBoolean("active"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                user.setRoles(getUserRoles(user.getId()));
                users.add(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar usuarios", e);
        }

        return users;
    }

    /**
     * Verificar si un usuario existe
     */
    public boolean userExists(String username) {
        return findByUsername(username) != null;
    }
}
