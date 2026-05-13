package com.freshchain.admin.service;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.admin.repository.AdminLocationRepository;
import com.freshchain.admin.repository.AdminUserRepository;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.UserBean;
import com.freshchain.bean.WarehouseBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AdminUserService {
    private final AdminUserRepository userRepository;
    private final AdminLocationRepository locationRepository;

    public AdminUserService(AdminUserRepository userRepository, AdminLocationRepository locationRepository) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
    }

    public List<UserBean> getAllUsersWithDetails() {
        return userRepository.getAllUsersWithDetails();
    }

    public List<String> roleOptions() {
        List<String> roles = new ArrayList<>();
        roles.add(DomainTypes.Role.ADMIN);
        roles.add(DomainTypes.Role.STORE_STAFF);
        roles.add(DomainTypes.Role.WAREHOUSE_STAFF);
        return roles;
    }

    public Optional<UserBean> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean deleteUser(String id) {
        return userRepository.deleteUser(id);
    }

    public List<UserBean> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public List<CountryBean> getAllCountries() {
        return locationRepository.getAllCountries();
    }

    public List<CityBean> getCitiesByCountryId(String countryId) {
        return locationRepository.getCitiesByCountryId(countryId);
    }

    public List<ShopBean> getShopsByCityId(String cityId) {
        return locationRepository.getShopsByCityId(cityId);
    }

    public List<WarehouseBean> getWarehousesByCityId(String cityId) {
        return locationRepository.getWarehousesByCityId(cityId);
    }

    public boolean createUser(UserBean user) {
        return userRepository.addUser(user);
    }

    public boolean updateUser(UserBean user) {
        return userRepository.updateUser(user);
    }
}
