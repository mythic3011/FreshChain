package com.freshchain.admin.web;

import com.freshchain.admin.repository.JpaAdminCityRepository;
import com.freshchain.admin.repository.JpaAdminCountryRepository;
import com.freshchain.admin.repository.JpaAdminLocationRepository;
import com.freshchain.admin.repository.JpaAdminShopRepository;
import com.freshchain.admin.repository.JpaAdminUserRepository;
import com.freshchain.admin.repository.JpaAdminWarehouseRepository;
import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminUserService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.inventory.repository.JpaInventoryFruitRepository;
import com.freshchain.inventory.service.InventoryFruitService;
import jakarta.servlet.ServletContext;

public final class AdminWebDependencies {
    private AdminWebDependencies() {
    }

    public static AdminWebDependencies from(ServletContext context) {
        return new AdminWebDependencies();
    }

    public AdminUserService adminUserService() {
        return new AdminUserService(
                new JpaAdminUserRepository(),
                new JpaAdminLocationRepository()
        );
    }

    public AdminCountryService adminCountryService() {
        return new AdminCountryService(new JpaAdminCountryRepository());
    }

    public AdminCityService adminCityService() {
        return new AdminCityService(new JpaAdminCityRepository());
    }

    public AdminShopService adminShopService() {
        return new AdminShopService(new JpaAdminShopRepository());
    }

    public AdminWarehouseService adminWarehouseService() {
        return new AdminWarehouseService(new JpaAdminWarehouseRepository());
    }

    public InventoryFruitService inventoryFruitService() {
        return new InventoryFruitService(new JpaInventoryFruitRepository());
    }
}
