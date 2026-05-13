package com.freshchain.auth.service;

import com.freshchain.auth.repository.AuthUserRepository;
import com.freshchain.bean.UserBean;
import com.freshchain.security.PasswordHasher;
import java.util.Optional;

public final class AuthService {
    private final AuthUserRepository userRepository;

    public AuthService(AuthUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserBean> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }

        if (!userRepository.isValidUser(username, password)) {
            return Optional.empty();
        }

        Optional<UserBean> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            return Optional.empty();
        }

        if (PasswordHasher.needsUpgrade(user.get().getPassword())) {
            userRepository.migratePasswordToHash(username, password);
            return userRepository.findByUsername(username);
        }

        return user;
    }
}
