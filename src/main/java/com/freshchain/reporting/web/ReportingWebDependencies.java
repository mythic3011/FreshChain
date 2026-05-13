package com.freshchain.reporting.web;

import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.DeliveryDB;
import com.freshchain.db.ReserveDB;
import com.freshchain.db.ShopDB;
import com.freshchain.reporting.repository.JdbcConsumptionReportRepository;
import com.freshchain.reporting.repository.JdbcReserveNeedsReportRepository;
import com.freshchain.reporting.service.ConsumptionReportService;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class ReportingWebDependencies {
    private final DbConnectionConfig config;

    private ReportingWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static ReportingWebDependencies from(ServletContext context) {
        return new ReportingWebDependencies(DbConnectionConfig.from(context));
    }

    public ConsumptionReportService consumptionReportService() {
        return new ConsumptionReportService(new JdbcConsumptionReportRepository(deliveryDb(), shopDb(), cityDb(), countryDb()));
    }

    public ReserveNeedsReportService reserveNeedsReportService() {
        return new ReserveNeedsReportService(new JdbcReserveNeedsReportRepository(reserveDb()));
    }

    private DeliveryDB deliveryDb() {
        return new DeliveryDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private ShopDB shopDb() {
        return new ShopDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CityDB cityDb() {
        return new CityDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CountryDB countryDb() {
        return new CountryDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private ReserveDB reserveDb() {
        return new ReserveDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
