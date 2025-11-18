package com.uptc.software2.service;

import com.uptc.software2.model.Product;
import org.apache.shiro.authz.AuthorizationException;

import java.util.List;

/**
 * Servicio CRUD protegido con autorización
 */
public class SecuredProductService {

    private final ProductService productService;
    private final AuthorizationService authService;

    public SecuredProductService() {
        this.productService = new ProductService();
        this.authService = new AuthorizationService();
    }

    /**
     * Crear producto - Requiere permiso product:create
     */
    public Product create(Product product) {
        try {
            authService.requirePermission("product:create");
            return productService.create(product);
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para crear productos");
            throw e;
        }
    }

    /**
     * Leer producto - Requiere permiso product:read
     */
    public Product findById(Long id) {
        try {
            authService.requirePermission("product:read");
            return productService.findById(id).orElse(null);
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para leer productos");
            throw e;
        }
    }

    /**
     * Listar productos - Requiere permiso product:read
     */
    public List<Product> findAll() {
        try {
            authService.requirePermission("product:read");
            return productService.findAll();
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para listar productos");
            throw e;
        }
    }

    /**
     * Actualizar producto - Requiere permiso product:update
     */
    public boolean update(Product product) {
        try {
            authService.requirePermission("product:update");
            return productService.update(product);
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para actualizar productos");
            throw e;
        }
    }

    /**
     * Eliminar producto - Requiere permiso product:delete
     */
    public boolean delete(Long id) {
        try {
            authService.requirePermission("product:delete");
            return productService.delete(id);
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para eliminar productos");
            throw e;
        }
    }

    /**
     * Generar reporte - Requiere permiso report:view
     */
    public void generateReport() {
        try {
            authService.requirePermission("report:view");
            List<Product> products = productService.findAll();

            System.out.println("\n========== REPORTE DE PRODUCTOS ==========");
            System.out.println("Total de productos: " + products.size());

            double totalValue = 0;
            int totalStock = 0;

            for (Product p : products) {
                totalValue += p.getPrice() * p.getStock();
                totalStock += p.getStock();
            }

            System.out.println("Stock total: " + totalStock + " unidades");
            System.out.println("Valor total de inventario: $" + String.format("%.2f", totalValue));
            System.out.println("===========================================\n");

        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para ver reportes");
            throw e;
        }
    }

    /**
     * Gestionar usuarios - Requiere permiso user:manage
     */
    public void manageUsers() {
        try {
            authService.requirePermission("user:manage");
            System.out.println("✓ Acceso concedido a gestión de usuarios");
        } catch (AuthorizationException e) {
            System.out.println("⚠️  No tiene permiso para gestionar usuarios");
            throw e;
        }
    }
}
