package com.example.bank.entity;

import java.math.BigDecimal;

public enum TransactionType {
    DEPOSIT(new BigDecimal("10000.00")),
    WITHDRAW(new BigDecimal("8000.00")),
    TRANSFER(new BigDecimal("8000.00"));

    // Maximum total amount a holder can do of this type per day
    private final BigDecimal dailyLimit;

    TransactionType(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }
}
