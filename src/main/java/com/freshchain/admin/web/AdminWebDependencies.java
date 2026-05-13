package com.freshchain.admin.web;

import com.freshchain.admin.repository.JdbcAdminCityRepository;
import com.freshchain.admin.repository.JdbcAdminCountryRepository;
import com.freshchain.admin.repository.JdbcAdminLocationRepository;
import com.freshchain.admin.repository.JdbcAdminShopRepository;
import com.freshchain.admin.repository.JdbcAdminUserRepository;
import com.freshchain.admin.repository.JdbcAdminWarehouseRepository;
import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminUserService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.ShopDB;
import com.freshchain.db.UserDB;
import com.freshchain.db.WarehouseDB;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class AdminWebDependencies {
    private final DbConnectionConfig config;

    private AdminWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static AdminWebDependencies from(ServletContext context) {
        return new AdminWebDependencies(DbConnectionConfig.from(context));
    }

    public AdminUserService adminUserService() {
        return new AdminUserService(
                new JdbcAdminUserRepository(userDb()),
                new JdbcAdminLocationRepository(countryDb(), cityDb(), shopDb(), warehouseDb())
        );
    }

    public AdminCountryService adminCountryService() {
        return new AdminCountryService(new JdbcAdminCountryRepository(countryDb()));
    }

    public AdminCityService adminCityService() {
        return new AdminCityService(new JdbcAdminCityRepository(cityDb(), countryDb()));
    }

    public AdminShopService adminShopService() {
        return new AdminShopService(new JdbcAdminShopRepository(shopDb(), cityDb(), countryDb()));
    }

    public AdminWarehouseService adminWarehouseService() {
        return new AdminWarehouseService(new JdbcAdminWarehouseRepository(warehouseDb(), cityDb(), countryDb()));
    }

    private UserDB userDb() {
        return new UserDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CountryDB countryDb() {
        return new CountryDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CityDB cityDb() {
        return new CityDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private ShopDB shopDb() {
        return new ShopDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private WarehouseDB warehouseDb() {
        return new WarehouseDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
