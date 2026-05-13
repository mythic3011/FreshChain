package com.freshchain.admin.repository;

import com.freshchain.bean.UserBean;
import com.freshchain.db.UserDB;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcAdminUserRepository implements AdminUserRepository {
    private final UserDB userDb;

    public JdbcAdminUserRepository(UserDB userDb) {
        this.userDb = userDb;
    }

    @Override
    public List<UserBean> getAllUsers() {
        return new ArrayList<>(userDb.getAllUsers());
    }

    @Override
    public List<UserBean> getAllUsersWithDetails() {
        return new ArrayList<>(userDb.getAllUsersWithDetails());
    }

    @Override
    public Optional<UserBean> findByUsername(String username) {
        return Optional.ofNullable(userDb.getUserByUsername(username));
    }

    @Override
    public boolean addUser(UserBean user) {
        return userDb.addUser(user);
    }

    @Override
    public boolean updateUser(UserBean user) {
        return userDb.updateUser(user);
    }

    @Override
    public boolean deleteUser(String id) {
        return userDb.deleteUser(id);
    }
}
