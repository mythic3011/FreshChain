package com.freshchain.shared.persistence;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.logging.Level;
import java.util.logging.Logger;

@WebListener
public final class PersistenceBootstrapListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(PersistenceBootstrapListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            EntityManagerProvider.initializeFromEnvironment();
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Failed to initialize JPA persistence during application startup.", ex);
            throw ex;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        EntityManagerProvider.shutdown();
    }
}
