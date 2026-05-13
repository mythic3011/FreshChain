package com.freshchain.delivery.web;

import com.freshchain.db.DeliveryDB;
import com.freshchain.db.StockDB;
import com.freshchain.delivery.repository.JdbcDeliveryWorkflowRepository;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class DeliveryWebDependencies {
    private final DbConnectionConfig config;

    private DeliveryWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static DeliveryWebDependencies from(ServletContext context) {
        return new DeliveryWebDependencies(DbConnectionConfig.from(context));
    }

    public DeliveryWorkflowService deliveryWorkflowService() {
        return new DeliveryWorkflowService(new JdbcDeliveryWorkflowRepository(deliveryDb(), stockDb()));
    }

    private DeliveryDB deliveryDb() {
        return new DeliveryDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private StockDB stockDb() {
        return new StockDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
