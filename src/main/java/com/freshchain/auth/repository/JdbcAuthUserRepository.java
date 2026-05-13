package com.freshchain.auth.repository;

import com.freshchain.bean.UserBean;
import com.freshchain.db.UserDB;
import java.util.Optional;

public final class JdbcAuthUserRepository implements AuthUserRepository {
    private final UserDB userDb;

    public JdbcAuthUserRepository(UserDB userDb) {
        this.userDb = userDb;
    }

    @Override
    public boolean isValidUser(String username, String password) {
        return userDb.isValidUser(username, password);
    }

    @Override
    public Optional<UserBean> findByUsername(String username) {
        return Optional.ofNullable(userDb.getUserByUsername(username));
    }

    @Override
    public void migratePasswordToHash(String username, String plainTextPassword) {
        userDb.migratePasswordToHash(username, plainTextPassword);
    }
}
