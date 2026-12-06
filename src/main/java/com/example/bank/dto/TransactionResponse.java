package com.example.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.bank.entity.TransactionType;

public class TransactionResponse {

    private Integer trId;
    private TransactionType trType;
    private BigDecimal amount;
    private Integer holderId;
    private Integer receiverId;
    private LocalDateTime timeStamp;
    private BigDecimal balanceAfterTransaction;

    public TransactionResponse() {}

    public TransactionResponse(Integer trId, TransactionType trType, BigDecimal amount,
                               Integer holderId, Integer receiverId, LocalDateTime timeStamp,
                               BigDecimal balanceAfterTransaction) {
        this.trId = trId;
        this.trType = trType;
        this.amount = amount;
        this.holderId = holderId;
        this.receiverId = receiverId;
        this.timeStamp = timeStamp;
        this.balanceAfterTransaction = balanceAfterTransaction;
    }

    public Integer getTrId() { return trId; }
    public TransactionType getTrType() { return trType; }
    public BigDecimal getAmount() { return amount; }
    public Integer getHolderId() { return holderId; }
    public Integer getReceiverId() { return receiverId; }
    public LocalDateTime getTimeStamp() { return timeStamp; }
    public BigDecimal getBalanceAfterTransaction() { return balanceAfterTransaction; }
}
