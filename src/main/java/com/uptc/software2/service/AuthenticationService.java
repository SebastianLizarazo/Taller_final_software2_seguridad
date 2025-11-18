package com.uptc.software2.service;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.Subject;

import java.util.Date;

/**
 * Servicio de autenticación y gestión de sesiones
 */
public class AuthenticationService {

    /**
     * Iniciar sesión
     */
    public boolean login(String username, String password) {
        Subject currentUser = SecurityUtils.getSubject();

        // Si ya está autenticado, cerrar sesión primero
        if (currentUser.isAuthenticated()) {
            System.out.println("Ya hay una sesión activa. Cerrando sesión anterior...");
            currentUser.logout();
        }

        UsernamePasswordToken token = new UsernamePasswordToken(username, password);
        token.setRememberMe(false);

        try {
            System.out.println("\n🔐 Intentando autenticar usuario: " + username);
            currentUser.login(token);

            System.out.println("✓ LOGIN EXITOSO");
            System.out.println("  Usuario: " + username);

            // Obtener información de la sesión
            Session session = currentUser.getSession();
            System.out.println("\n📋 INFORMACIÓN DE SESIÓN:");
            System.out.println("  ID de sesión: " + session.getId());
            System.out.println("  Fecha de creación: " + new Date(session.getStartTimestamp().getTime()));
            System.out.println("  Último acceso: " + new Date(session.getLastAccessTime().getTime()));
            System.out.println("  Timeout: " + (session.getTimeout() / 1000 / 60) + " minutos");
            System.out.println("  Host: " + session.getHost());

            // Guardar username en la sesión
            session.setAttribute("username", username);

            return true;

        } catch (UnknownAccountException e) {
            System.out.println("✗ LOGIN FALLIDO: Usuario no encontrado");
            return false;

        } catch (IncorrectCredentialsException e) {
            System.out.println("✗ LOGIN FALLIDO: Contraseña incorrecta");
            return false;

        } catch (LockedAccountException e) {
            System.out.println("✗ LOGIN FALLIDO: Cuenta bloqueada");
            return false;

        } catch (AuthenticationException e) {
            System.out.println("✗ LOGIN FALLIDO: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cerrar sesión
     */
    public void logout() {
        Subject currentUser = SecurityUtils.getSubject();

        if (currentUser.isAuthenticated()) {
            String username = (String) currentUser.getPrincipal();
            System.out.println("\n👋 Cerrando sesión de: " + username);
            currentUser.logout();
            System.out.println("✓ Sesión cerrada correctamente");
        } else {
            System.out.println("⚠️  No hay sesión activa para cerrar");
        }
    }

    /**
     * Verificar si hay un usuario autenticado
     */
    public boolean isAuthenticated() {
        return SecurityUtils.getSubject().isAuthenticated();
    }

    /**
     * Obtener el usuario actual
     */
    public String getCurrentUsername() {
        Subject currentUser = SecurityUtils.getSubject();
        if (currentUser.isAuthenticated()) {
            return (String) currentUser.getPrincipal();
        }
        return null;
    }

    /**
     * Mostrar información de la sesión actual
     */
    public void displaySessionInfo() {
        Subject currentUser = SecurityUtils.getSubject();

        if (!currentUser.isAuthenticated()) {
            System.out.println("⚠️  No hay sesión activa");
            return;
        }

        Session session = currentUser.getSession();
        String username = (String) currentUser.getPrincipal();

        System.out.println("\n📋 INFORMACIÓN DE SESIÓN ACTUAL:");
        System.out.println("  Usuario: " + username);
        System.out.println("  ID de sesión: " + session.getId());
        System.out.println("  Fecha de creación: " + new Date(session.getStartTimestamp().getTime()));
        System.out.println("  Último acceso: " + new Date(session.getLastAccessTime().getTime()));
        System.out.println("  Timeout: " + (session.getTimeout() / 1000 / 60) + " minutos");

        // Calcular tiempo de sesión
        long sessionTime = System.currentTimeMillis() - session.getStartTimestamp().getTime();
        long minutes = sessionTime / 1000 / 60;
        long seconds = (sessionTime / 1000) % 60;
        System.out.println("  Tiempo de sesión: " + minutes + " min " + seconds + " seg");

        // Mostrar atributos de sesión
        System.out.println("  Atributos: " + session.getAttributeKeys());
    }

    /**
     * Verificar acceso a ruta protegida después de logout
     */
    public boolean verifyProtectedAccess() {
        Subject currentUser = SecurityUtils.getSubject();

        if (!currentUser.isAuthenticated()) {
            System.out.println("✗ ACCESO DENEGADO: Debe iniciar sesión");
            return false;
        }

        System.out.println("✓ ACCESO PERMITIDO: Sesión válida");
        return true;
    }
}
