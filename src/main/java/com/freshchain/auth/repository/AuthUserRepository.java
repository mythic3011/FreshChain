package com.freshchain.auth.repository;

import com.freshchain.bean.UserBean;
import java.util.Optional;

public interface AuthUserRepository {
    boolean isValidUser(String username, String password);
    Optional<UserBean> findByUsername(String username);
    void migratePasswordToHash(String username, String plainTextPassword);
}
