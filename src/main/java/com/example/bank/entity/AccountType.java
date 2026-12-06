package com.example.bank.entity;

import java.math.BigDecimal;

public enum AccountType {
    SAVINGS(new BigDecimal("1000.00")),
    CURRENT(new BigDecimal("1500.00"));

    private final BigDecimal minBalance;

    AccountType(BigDecimal minBalance) {
        this.minBalance = minBalance;
    }

    public BigDecimal getMinBalance() {
        return minBalance;
    }
}
