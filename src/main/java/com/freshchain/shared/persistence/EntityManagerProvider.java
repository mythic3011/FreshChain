package com.freshchain.shared.persistence;

import com.freshchain.shared.config.DbConnectionConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class EntityManagerProvider {
    private static final Logger LOGGER = Logger.getLogger(EntityManagerProvider.class.getName());

    private static volatile EntityManagerFactory emf;
    private static volatile HikariDataSource dataSource;
    private static volatile DbConnectionConfig activeConfig;

    private EntityManagerProvider() {
    }

    public static synchronized void configure(DbConnectionConfig config) {
        if (activeConfig != null && !activeConfig.equals(config)) {
            throw new IllegalStateException("EntityManagerProvider is already configured with a different DB configuration.");
        }
        initialize(config);
    }

    public static synchronized void initializeFromEnvironment() {
        initialize(DbConnectionConfig.fromEnvironment());
    }

    private static void initialize(DbConnectionConfig config) {
        if (emf != null) {
            return;
        }
        LOGGER.info("Initializing FreshChainPU EntityManagerFactory using HikariCP DataSource.");

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.dbUrl());
        hikariConfig.setUsername(config.dbUser());
        hikariConfig.setPassword(config.dbPassword());
        hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
        hikariConfig.addDataSourceProperty("useUnicode", "true");
        hikariConfig.addDataSourceProperty("characterEncoding", "UTF-8");
        hikariConfig.addDataSourceProperty("connectionCollation", "utf8mb4_unicode_ci");
        hikariConfig.setMaximumPoolSize(config.poolSize());
        hikariConfig.setMinimumIdle(Math.min(2, config.poolSize()));
        hikariConfig.setPoolName("FreshChainHikariPool");
        hikariConfig.setInitializationFailTimeout(30000);

        HikariDataSource hikari = new HikariDataSource(hikariConfig);
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.connection.datasource", hikari);
        properties.put("jakarta.persistence.nonJtaDataSource", hikari);
        properties.put("hibernate.hikari.maximumPoolSize", String.valueOf(config.poolSize()));

        try {
            EntityManagerFactory factory = Persistence.createEntityManagerFactory("FreshChainPU", properties);
            activeConfig = config;
            dataSource = hikari;
            emf = factory;
        } catch (RuntimeException ex) {
            try {
                hikari.close();
            } catch (RuntimeException closeEx) {
                LOGGER.log(Level.WARNING, "Failed to close HikariDataSource after EMF initialization failure.", closeEx);
            }
            throw ex;
        }
    }

    public static EntityManager createEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("EntityManagerProvider is not configured");
        }
        return emf.createEntityManager();
    }

    public static synchronized void shutdown() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
        activeConfig = null;
    }
}
