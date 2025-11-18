package com.uptc.software2.service;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.subject.Subject;

import java.util.Arrays;
import java.util.List;

/**
 * Servicio de autorización con roles y permisos
 */
public class AuthorizationService {

    /**
     * Verificar si el usuario tiene un rol específico
     */
    public boolean hasRole(String role) {
        Subject currentUser = SecurityUtils.getSubject();
        return currentUser.hasRole(role);
    }

    /**
     * Verificar si el usuario tiene todos los roles especificados
     */
    public boolean hasAllRoles(String... roles) {
        Subject currentUser = SecurityUtils.getSubject();
        return currentUser.hasAllRoles(Arrays.asList(roles));
    }

    /**
     * Verificar si el usuario tiene alguno de los roles especificados
     */
    public boolean hasAnyRole(String... roles) {
        Subject currentUser = SecurityUtils.getSubject();
        boolean[] results = currentUser.hasRoles(Arrays.asList(roles));
        for (boolean result : results) {
            if (result)
                return true;
        }
        return false;
    }

    /**
     * Verificar si el usuario tiene un permiso específico
     */
    public boolean hasPermission(String permission) {
        Subject currentUser = SecurityUtils.getSubject();
        return currentUser.isPermitted(permission);
    }

    /**
     * Verificar si el usuario tiene todos los permisos especificados
     */
    public boolean hasAllPermissions(String... permissions) {
        Subject currentUser = SecurityUtils.getSubject();
        return currentUser.isPermittedAll(permissions);
    }

    /**
     * Requerir rol - lanza excepción si no lo tiene
     */
    public void requireRole(String role) {
        Subject currentUser = SecurityUtils.getSubject();
        try {
            currentUser.checkRole(role);
            System.out.println("✓ Autorización verificada: Rol '" + role + "'");
        } catch (AuthorizationException e) {
            System.out.println("✗ ACCESO DENEGADO: Se requiere rol '" + role + "'");
            throw e;
        }
    }

    /**
     * Requerir permisos - lanza excepción si no los tiene
     */
    public void requirePermission(String permission) {
        Subject currentUser = SecurityUtils.getSubject();
        try {
            currentUser.checkPermission(permission);
            System.out.println("✓ Autorización verificada: Permiso '" + permission + "'");
        } catch (AuthorizationException e) {
            System.out.println("✗ ACCESO DENEGADO: Se requiere permiso '" + permission + "'");
            throw e;
        }
    }

    /**
     * Mostrar roles y permisos del usuario actual
     */
    public void displayCurrentUserAuthorities() {
        Subject currentUser = SecurityUtils.getSubject();

        if (!currentUser.isAuthenticated()) {
            System.out.println("⚠️  No hay usuario autenticado");
            return;
        }

        String username = (String) currentUser.getPrincipal();

        System.out.println("\n🔐 AUTORIDADES DEL USUARIO: " + username);

        // Verificar roles
        System.out.println("\n--- ROLES ---");
        List<String> allRoles = Arrays.asList("ADMIN", "MANAGER", "USER");
        for (String role : allRoles) {
            boolean has = currentUser.hasRole(role);
            System.out.println("  " + role + ": " + (has ? "✓ SÍ" : "✗ NO"));
        }

        // Verificar permisos
        System.out.println("\n--- PERMISOS ---");
        List<String> allPermissions = Arrays.asList(
                "product:create",
                "product:read",
                "product:update",
                "product:delete",
                "user:manage",
                "report:view");

        for (String permission : allPermissions) {
            boolean has = currentUser.isPermitted(permission);
            System.out.println("  " + permission + ": " + (has ? "✓ SÍ" : "✗ NO"));
        }
    }

    /**
     * Probar acceso con diferentes roles y permisos
     */
    public void demonstrateAccessControl() {
        Subject currentUser = SecurityUtils.getSubject();

        if (!currentUser.isAuthenticated()) {
            System.out.println("⚠️  Debe iniciar sesión primero");
            return;
        }

        String username = (String) currentUser.getPrincipal();

        System.out.println("\n========== DEMOSTRACIÓN DE CONTROL DE ACCESO ==========");
        System.out.println("Usuario: " + username);

        // Prueba 1: Verificar rol ADMIN
        System.out.println("\n--- Prueba 1: Verificar rol ADMIN ---");
        if (hasRole("ADMIN")) {
            System.out.println("✓ Usuario tiene rol ADMIN");
        } else {
            System.out.println("✗ Usuario NO tiene rol ADMIN");
        }

        // Prueba 2: Verificar permiso product:create
        System.out.println("\n--- Prueba 2: Verificar permiso product:create ---");
        if (hasPermission("product:create")) {
            System.out.println("✓ Usuario puede crear productos");
        } else {
            System.out.println("✗ Usuario NO puede crear productos");
        }

        // Prueba 3: Verificar permiso product:delete
        System.out.println("\n--- Prueba 3: Verificar permiso product:delete ---");
        if (hasPermission("product:delete")) {
            System.out.println("✓ Usuario puede eliminar productos");
        } else {
            System.out.println("✗ Usuario NO puede eliminar productos");
        }

        // Prueba 4: Verificar permiso user:manage
        System.out.println("\n--- Prueba 4: Verificar permiso user:manage ---");
        if (hasPermission("user:manage")) {
            System.out.println("✓ Usuario puede gestionar usuarios");
        } else {
            System.out.println("✗ Usuario NO puede gestionar usuarios");
        }

        System.out.println("=======================================================\n");
    }

    /**
     * Intentar operación que requiere permiso específico
     */
    public void attemptProtectedOperation(String permission, String operationName) {
        try {
            requirePermission(permission);
            System.out.println("✓ Operación '" + operationName + "' ejecutada con éxito");
        } catch (AuthorizationException e) {
            System.out.println("✗ Operación '" + operationName + "' denegada - Permiso requerido: " + permission);
        }
    }
}
