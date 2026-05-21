package com.freshchain.reporting.repository;

import com.freshchain.bean.DeliveryBean;
import java.util.List;

public interface ConsumptionReportRepository {
    List<DeliveryBean> queryDeliveries(String scopeType, String scopeValue);
}
