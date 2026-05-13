package com.freshchain.auth.repository;

import com.freshchain.auth.persistence.UserEntity;
import com.freshchain.bean.UserBean;
import com.freshchain.security.PasswordHasher;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;
import java.util.Optional;

public final class JpaAuthUserRepository extends AbstractJpaRepositorySupport implements AuthUserRepository {

    @Override
    public boolean isValidUser(String username, String password) {
        return inReadOnly(em -> findUserEntityByUsername(em, username)
                .map(user -> PasswordHasher.verify(password, user.getPassword()))
                .orElse(false));
    }

    @Override
    public Optional<UserBean> findByUsername(String username) {
        return inReadOnly(em -> findUserEntityByUsername(em, username).map(JpaAuthUserRepository::toBean));
    }

    @Override
    public void migratePasswordToHash(String username, String plainTextPassword) {
        inTx(em -> {
            Optional<UserEntity> user = findUserEntityByUsername(em, username);
            user.ifPresent(entity -> entity.setPassword(PasswordHasher.hash(plainTextPassword)));
            return null;
        });
    }

    private Optional<UserEntity> findUserEntityByUsername(jakarta.persistence.EntityManager em, String username) {
        List<UserEntity> users = em.createQuery(
                        "select u from UserEntity u where u.username = :username",
                        UserEntity.class)
                .setParameter("username", username)
                .setMaxResults(1)
                .getResultList();
        if (users.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(users.get(0));
    }

    private static UserBean toBean(UserEntity entity) {
        UserBean user = new UserBean();
        user.setUid(entity.getId() == null ? null : String.valueOf(entity.getId()));
        user.setUsername(entity.getUsername());
        user.setPassword(entity.getPassword());
        user.setRole(entity.getRole());
        user.setStore_id(entity.getStoreId());
        user.setWarehouse_id(entity.getWarehouseId());
        return user;
    }
}
