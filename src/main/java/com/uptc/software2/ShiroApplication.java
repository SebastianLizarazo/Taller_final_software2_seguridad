package com.uptc.software2;

import com.uptc.software2.database.DatabaseManager;
import com.uptc.software2.model.Product;
import com.uptc.software2.security.PasswordHasher;
import com.uptc.software2.security.ShiroConfiguration;
import com.uptc.software2.service.*;

import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Aplicación principal con Apache Shiro
 */
public class ShiroApplication {

    private static final Scanner scanner = new Scanner(System.in);
    private static UserService userService;
    private static AuthenticationService authService;
    private static AuthorizationService authzService;
    private static SecuredProductService productService;

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   SISTEMA CRUD CON APACHE SHIRO - UPTC SOFTWARE II    ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        // Inicializar base de datos
        System.out.println("Inicializando base de datos...");
        DatabaseManager.getInstance();

        // Inicializar Apache Shiro
        System.out.println("Inicializando Apache Shiro...");
        ShiroConfiguration.initialize();

        // Inicializar servicios
        userService = new UserService();
        authService = new AuthenticationService();
        authzService = new AuthorizationService();
        productService = new SecuredProductService();

        // Crear usuarios de demostración si no existen
        createDemoUsers();

        // Menú principal
        showMainMenu();

        // Cerrar recursos
        DatabaseManager.getInstance().close();
        scanner.close();
    }

    private static void createDemoUsers() {
        try {
            if (!userService.userExists("admin")) {
                Set<String> adminRoles = new HashSet<>();
                adminRoles.add("ADMIN");
                userService.register("admin", "admin123", "admin@example.com", adminRoles);
            }

            if (!userService.userExists("manager")) {
                Set<String> managerRoles = new HashSet<>();
                managerRoles.add("MANAGER");
                userService.register("manager", "manager123", "manager@example.com", managerRoles);
            }

            if (!userService.userExists("user")) {
                Set<String> userRoles = new HashSet<>();
                userRoles.add("USER");
                userService.register("user", "user123", "user@example.com", userRoles);
            }

            System.out.println("\n✓ Usuarios de demostración creados:");
            System.out.println("  - admin / admin123 (Rol: ADMIN)");
            System.out.println("  - manager / manager123 (Rol: MANAGER)");
            System.out.println("  - user / user123 (Rol: USER)");
        } catch (Exception e) {
            // Usuarios ya existen
        }
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\n╔════════════════════════════════════════════════════════╗");
            System.out.println("║                    MENÚ PRINCIPAL                      ║");
            System.out.println("╚════════════════════════════════════════════════════════╝");

            if (authService.isAuthenticated()) {
                System.out.println("  👤 Usuario: " + authService.getCurrentUsername());
                System.out.println();
                System.out.println("  1. Gestión de Productos (CRUD)");
                System.out.println("  2. Ver roles y permisos");
                System.out.println("  3. Ver información de sesión");
                System.out.println("  4. Demostración de control de acceso");
                System.out.println("  5. Generar reporte de productos");
                System.out.println("  6. Cerrar sesión");
                System.out.println("  7. Demostración de criptografía");
                System.out.println("  0. Salir");
            } else {
                System.out.println("  1. Iniciar sesión");
                System.out.println("  2. Registrar usuario");
                System.out.println("  3. Listar usuarios");
                System.out.println("  4. Demostración de criptografía (sin login)");
                System.out.println("  0. Salir");
            }

            System.out.print("\nSeleccione una opción: ");
            String option = scanner.nextLine().trim();

            if (authService.isAuthenticated()) {
                handleAuthenticatedMenu(option);
            } else {
                handleUnauthenticatedMenu(option);
            }
        }
    }

    private static void handleUnauthenticatedMenu(String option) {
        switch (option) {
            case "1" -> login();
            case "2" -> register();
            case "3" -> listUsers();
            case "4" -> demonstrateCryptography();
            case "0" -> {
                System.out.println("\n¡Hasta pronto!");
                System.exit(0);
            }
            default -> System.out.println("⚠️  Opción no válida");
        }
    }

    private static void handleAuthenticatedMenu(String option) {
        switch (option) {
            case "1" -> productMenu();
            case "2" -> authzService.displayCurrentUserAuthorities();
            case "3" -> authService.displaySessionInfo();
            case "4" -> authzService.demonstrateAccessControl();
            case "5" -> generateReport();
            case "6" -> logout();
            case "7" -> demonstrateCryptography();
            case "0" -> {
                authService.logout();
                System.out.println("\n¡Hasta pronto!");
                System.exit(0);
            }
            default -> System.out.println("⚠️  Opción no válida");
        }
    }

    private static void login() {
        System.out.println("\n--- INICIAR SESIÓN ---");
        System.out.print("Usuario: ");
        String username = scanner.nextLine().trim();
        System.out.print("Contraseña: ");
        String password = scanner.nextLine().trim();

        boolean success = authService.login(username, password);

        if (success) {
            authzService.displayCurrentUserAuthorities();
        }
    }

    private static void logout() {
        authService.logout();

        // Intentar acceder a recurso protegido después de logout
        System.out.println("\n--- Verificando acceso después de logout ---");
        authService.verifyProtectedAccess();
    }

    private static void register() {
        System.out.println("\n--- REGISTRAR NUEVO USUARIO ---");
        System.out.print("Usuario: ");
        String username = scanner.nextLine().trim();
        System.out.print("Contraseña: ");
        String password = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.println("\nSeleccione roles (separados por coma):");
        System.out.println("  ADMIN, MANAGER, USER");
        System.out.print("Roles: ");
        String rolesInput = scanner.nextLine().trim();

        Set<String> roles = new HashSet<>();
        for (String role : rolesInput.split(",")) {
            roles.add(role.trim().toUpperCase());
        }

        try {
            userService.register(username, password, email, roles);

            // Mostrar análisis del hash generado
            var user = userService.findByUsername(username);
            if (user != null) {
                PasswordHasher.analyzeHash(user.getPassword());
            }
        } catch (Exception e) {
            System.out.println("✗ Error al registrar usuario: " + e.getMessage());
        }
    }

    private static void listUsers() {
        System.out.println("\n--- LISTA DE USUARIOS ---");
        List<com.uptc.software2.model.User> users = userService.findAll();

        if (users.isEmpty()) {
            System.out.println("No hay usuarios registrados");
        } else {
            for (var user : users) {
                System.out.println(user);
            }
        }
    }

    private static void productMenu() {
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║              GESTIÓN DE PRODUCTOS (CRUD)               ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println("  1. Crear producto");
        System.out.println("  2. Listar productos");
        System.out.println("  3. Buscar producto por ID");
        System.out.println("  4. Actualizar producto");
        System.out.println("  5. Eliminar producto");
        System.out.println("  0. Volver");

        System.out.print("\nSeleccione una opción: ");
        String option = scanner.nextLine().trim();

        switch (option) {
            case "1" -> createProduct();
            case "2" -> listProducts();
            case "3" -> findProduct();
            case "4" -> updateProduct();
            case "5" -> deleteProduct();
            case "0" -> {
            }
            default -> System.out.println("⚠️  Opción no válida");
        }
    }

    private static void createProduct() {
        try {
            System.out.println("\n--- CREAR PRODUCTO ---");
            System.out.print("Nombre: ");
            String name = scanner.nextLine().trim();
            System.out.print("Descripción: ");
            String description = scanner.nextLine().trim();
            System.out.print("Precio: ");
            Double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Stock: ");
            Integer stock = Integer.parseInt(scanner.nextLine().trim());

            Product product = new Product(name, description, price, stock);
            productService.create(product);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void listProducts() {
        try {
            System.out.println("\n--- LISTA DE PRODUCTOS ---");
            List<Product> products = productService.findAll();

            if (products.isEmpty()) {
                System.out.println("No hay productos registrados");
            } else {
                System.out.printf("%-5s %-20s %-30s %-10s %-10s%n", "ID", "Nombre", "Descripción", "Precio", "Stock");
                System.out.println("─".repeat(80));
                for (Product p : products) {
                    System.out.printf("%-5d %-20s %-30s $%-9.2f %-10d%n",
                            p.getId(),
                            p.getName(),
                            p.getDescription().length() > 30 ? p.getDescription().substring(0, 27) + "..."
                                    : p.getDescription(),
                            p.getPrice(),
                            p.getStock());
                }
            }
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void findProduct() {
        try {
            System.out.println("\n--- BUSCAR PRODUCTO ---");
            System.out.print("ID del producto: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            Product product = productService.findById(id);
            if (product != null) {
                System.out.println(product);
            } else {
                System.out.println("Producto no encontrado");
            }
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void updateProduct() {
        try {
            System.out.println("\n--- ACTUALIZAR PRODUCTO ---");
            System.out.print("ID del producto: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            Product product = productService.findById(id);
            if (product == null) {
                System.out.println("Producto no encontrado");
                return;
            }

            System.out.print("Nuevo nombre [" + product.getName() + "]: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty())
                product.setName(name);

            System.out.print("Nueva descripción [" + product.getDescription() + "]: ");
            String description = scanner.nextLine().trim();
            if (!description.isEmpty())
                product.setDescription(description);

            System.out.print("Nuevo precio [" + product.getPrice() + "]: ");
            String priceStr = scanner.nextLine().trim();
            if (!priceStr.isEmpty())
                product.setPrice(Double.parseDouble(priceStr));

            System.out.print("Nuevo stock [" + product.getStock() + "]: ");
            String stockStr = scanner.nextLine().trim();
            if (!stockStr.isEmpty())
                product.setStock(Integer.parseInt(stockStr));

            productService.update(product);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void deleteProduct() {
        try {
            System.out.println("\n--- ELIMINAR PRODUCTO ---");
            System.out.print("ID del producto: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            productService.delete(id);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void generateReport() {
        try {
            productService.generateReport();
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void demonstrateCryptography() {
        System.out.println("\n--- DEMOSTRACIÓN DE CRIPTOGRAFÍA ---");
        System.out.print("Ingrese una contraseña para probar: ");
        String password = scanner.nextLine().trim();

        if (password.isEmpty()) {
            password = "MiContraseñaSegura123!";
        }

        PasswordHasher.demonstrateHashComparison(password);
    }
}
