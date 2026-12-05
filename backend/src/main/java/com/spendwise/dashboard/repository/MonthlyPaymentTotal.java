package com.spendwise.dashboard.repository;

import java.math.BigDecimal;

public interface MonthlyPaymentTotal {

    String getCurrency();

    Integer getPaymentYear();

    Integer getPaymentMonth();

    BigDecimal getAmount();
}
