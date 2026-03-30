package com.idc.admin.service;

import java.math.BigDecimal;

public interface IAlertService {
    void checkAndAlert(String metricType, BigDecimal value);
    void sendAlert(String metricType, BigDecimal value, BigDecimal threshold);
}
