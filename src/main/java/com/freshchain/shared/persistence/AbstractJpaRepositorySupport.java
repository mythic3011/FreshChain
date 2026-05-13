package com.freshchain.shared.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.function.Function;

public abstract class AbstractJpaRepositorySupport {

    protected <T> T inTx(Function<EntityManager, T> work) {
        EntityManager em = EntityManagerProvider.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    protected <T> T inReadOnly(Function<EntityManager, T> work) {
        EntityManager em = EntityManagerProvider.createEntityManager();
        try {
            return work.apply(em);
        } finally {
            em.close();
        }
    }
}
