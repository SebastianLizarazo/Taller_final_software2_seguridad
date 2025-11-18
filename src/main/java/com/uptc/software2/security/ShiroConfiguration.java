package com.uptc.software2.security;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.mgt.DefaultSecurityManager;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.realm.Realm;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;

/**
 * Configurador de Apache Shiro
 */
public class ShiroConfiguration {

    private static SecurityManager securityManager;

    /**
     * Inicializar SecurityManager con JdbcRealm personalizado
     */
    public static void initialize() {
        // Crear DataSource para la base de datos H2
        DataSource dataSource = createDataSource();

        // Crear Realm personalizado
        Realm realm = new CustomJdbcRealm(dataSource);

        // Crear SecurityManager
        DefaultSecurityManager sm = new DefaultSecurityManager(realm);
        securityManager = sm;

        // Configurar como SecurityManager global
        SecurityUtils.setSecurityManager(securityManager);

        System.out.println("✓ Apache Shiro inicializado correctamente");
        System.out.println("  - Realm: CustomJdbcRealm (con BCrypt)");
        System.out.println("  - Base de datos: H2 (embebida)");
    }

    /**
     * Crear DataSource para H2
     */
    private static DataSource createDataSource() {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:./data/shiro_app;AUTO_SERVER=TRUE");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        dataSource.setMaxTotal(10);
        dataSource.setMaxIdle(5);
        dataSource.setMinIdle(2);
        return dataSource;
    }

    public static SecurityManager getSecurityManager() {
        return securityManager;
    }
}
