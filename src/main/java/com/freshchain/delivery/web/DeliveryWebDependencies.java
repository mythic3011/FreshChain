package com.freshchain.delivery.web;

import com.freshchain.delivery.repository.JpaDeliveryWorkflowRepository;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import jakarta.servlet.ServletContext;

public final class DeliveryWebDependencies {
    private DeliveryWebDependencies() {
    }

    public static DeliveryWebDependencies from(ServletContext context) {
        return new DeliveryWebDependencies();
    }

    public DeliveryWorkflowService deliveryWorkflowService() {
        return new DeliveryWorkflowService(new JpaDeliveryWorkflowRepository());
    }
}
