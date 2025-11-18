package com.uptc.software2.security;

import org.apache.shiro.authc.*;
import org.apache.shiro.authc.credential.CredentialsMatcher;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * Custom Realm para Apache Shiro con BCrypt
 */
public class CustomJdbcRealm extends AuthorizingRealm {

    private DataSource dataSource;

    // Consultas SQL personalizadas
    private static final String AUTHENTICATION_QUERY = "SELECT password FROM users WHERE username = ? AND active = true";

    private static final String USER_ROLES_QUERY = "SELECT role_name FROM user_roles WHERE user_id = (SELECT id FROM users WHERE username = ?)";

    private static final String ROLE_PERMISSIONS_QUERY = "SELECT permission_name FROM role_permissions WHERE role_name = ?";

    public CustomJdbcRealm(DataSource dataSource) {
        super();
        this.dataSource = dataSource;

        // Configurar BCrypt como credential matcher
        setCredentialsMatcher(new BCryptCredentialsMatcher());

        // Habilitar cache de autorización
        setCachingEnabled(false); // Deshabilitado para desarrollo
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException {

        UsernamePasswordToken upToken = (UsernamePasswordToken) token;
        String username = upToken.getUsername();

        if (username == null) {
            throw new AccountException("Usuario nulo no permitido");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dataSource.getConnection();
            ps = conn.prepareStatement(AUTHENTICATION_QUERY);
            ps.setString(1, username);

            rs = ps.executeQuery();

            if (!rs.next()) {
                throw new UnknownAccountException("Usuario no encontrado: " + username);
            }

            String hashedPassword = rs.getString(1);

            if (hashedPassword == null) {
                throw new AuthenticationException("Contraseña nula en la base de datos");
            }

            return new SimpleAuthenticationInfo(username, hashedPassword, getName());

        } catch (SQLException e) {
            throw new AuthenticationException("Error de base de datos durante autenticación", e);
        } finally {
            closeResources(conn, ps, rs);
        }
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {

        String username = (String) getAvailablePrincipal(principals);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dataSource.getConnection();

            // Obtener roles
            Set<String> roleNames = new HashSet<>();
            ps = conn.prepareStatement(USER_ROLES_QUERY);
            ps.setString(1, username);
            rs = ps.executeQuery();

            while (rs.next()) {
                roleNames.add(rs.getString(1));
            }

            rs.close();
            ps.close();

            // Obtener permisos para cada rol
            Set<String> permissions = new HashSet<>();
            PreparedStatement permPs = conn.prepareStatement(ROLE_PERMISSIONS_QUERY);

            for (String role : roleNames) {
                permPs.setString(1, role);
                ResultSet permRs = permPs.executeQuery();

                while (permRs.next()) {
                    permissions.add(permRs.getString(1));
                }
                permRs.close();
            }

            permPs.close();

            SimpleAuthorizationInfo info = new SimpleAuthorizationInfo(roleNames);
            info.setStringPermissions(permissions);

            return info;

        } catch (SQLException e) {
            throw new AuthenticationException("Error de base de datos durante autorización", e);
        } finally {
            closeResources(conn, ps, rs);
        }
    }

    private void closeResources(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null)
                rs.close();
            if (ps != null)
                ps.close();
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Credential Matcher personalizado para BCrypt
     */
    private static class BCryptCredentialsMatcher implements CredentialsMatcher {
        @Override
        public boolean doCredentialsMatch(AuthenticationToken token, AuthenticationInfo info) {
            UsernamePasswordToken upToken = (UsernamePasswordToken) token;
            String plainPassword = new String(upToken.getPassword());
            String hashedPassword = (String) info.getCredentials();

            return PasswordHasher.verifyPassword(plainPassword, hashedPassword);
        }
    }
}
