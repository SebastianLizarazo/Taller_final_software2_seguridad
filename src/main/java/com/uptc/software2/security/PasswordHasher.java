package com.uptc.software2.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utilidad para hash de contraseñas con diferentes algoritmos
 */
public class PasswordHasher {

    // BCrypt con costo fuerte (12 rondas - recomendado)
    private static final int BCRYPT_COST_STRONG = 12;

    // BCrypt con costo débil (4 rondas - solo para demostración)
    private static final int BCRYPT_COST_WEAK = 4;

    /**
     * Hash con BCrypt fuerte (12 rondas)
     */
    public static String hashPasswordStrong(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST_STRONG, plainPassword.toCharArray());
    }

    /**
     * Hash con BCrypt débil (4 rondas) - SOLO PARA COMPARACIÓN
     */
    public static String hashPasswordWeak(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST_WEAK, plainPassword.toCharArray());
    }

    /**
     * Verificar contraseña contra hash BCrypt
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }

    /**
     * Demostración de hash débil vs fuerte
     */
    public static void demonstrateHashComparison(String password) {
        System.out.println("\n========== COMPARACIÓN DE HASH DÉBIL VS FUERTE ==========");
        System.out.println("Contraseña original: " + password);

        // Hash débil
        long startWeak = System.currentTimeMillis();
        String weakHash = hashPasswordWeak(password);
        long endWeak = System.currentTimeMillis();

        System.out.println("\n--- BCrypt DÉBIL (4 rondas) ---");
        System.out.println("Hash: " + weakHash);
        System.out.println("Tiempo: " + (endWeak - startWeak) + " ms");
        System.out.println("⚠️  INSEGURO: Vulnerable a ataques de fuerza bruta");

        // Hash fuerte
        long startStrong = System.currentTimeMillis();
        String strongHash = hashPasswordStrong(password);
        long endStrong = System.currentTimeMillis();

        System.out.println("\n--- BCrypt FUERTE (12 rondas) ---");
        System.out.println("Hash: " + strongHash);
        System.out.println("Tiempo: " + (endStrong - startStrong) + " ms");
        System.out.println("✓ SEGURO: Resistente a ataques de fuerza bruta");

        System.out.println("\n--- ANÁLISIS ---");
        System.out.println("Diferencia de tiempo: " + (endStrong - startWeak) + " ms");
        System.out.println(
                "Factor de incremento: ~" + Math.pow(2, BCRYPT_COST_STRONG - BCRYPT_COST_WEAK) + "x más costoso");
        System.out.println("==========================================================\n");
    }

    /**
     * Obtener información del hash
     */
    public static void analyzeHash(String hash) {
        System.out.println("\n--- ANÁLISIS DEL HASH ---");
        System.out.println("Hash completo: " + hash);

        if (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$")) {
            String[] parts = hash.split("\\$");
            if (parts.length >= 4) {
                System.out.println("Algoritmo: BCrypt");
                System.out.println("Versión: " + parts[1]);
                System.out.println("Costo (rondas): " + parts[2]);
                System.out.println("Salt + Hash: " + parts[3]);
            }
        }
        System.out.println("-------------------------\n");
    }
}
