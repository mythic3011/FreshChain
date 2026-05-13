package com.freshchain.shared.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class EntityManagerProvider {

    private static final EntityManagerFactory EMF = Persistence.createEntityManagerFactory("FreshChainPU");

    private EntityManagerProvider() {
    }

    public static EntityManager createEntityManager() {
        return EMF.createEntityManager();
    }
}
