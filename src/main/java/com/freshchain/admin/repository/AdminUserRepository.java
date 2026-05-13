package com.freshchain.admin.repository;

import com.freshchain.bean.UserBean;
import java.util.List;
import java.util.Optional;

public interface AdminUserRepository {
    List<UserBean> getAllUsers();
    List<UserBean> getAllUsersWithDetails();
    Optional<UserBean> findByUsername(String username);
    boolean addUser(UserBean user);
    boolean updateUser(UserBean user);
    boolean deleteUser(String id);
}
