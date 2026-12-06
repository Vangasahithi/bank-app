package com.example.bank.dto;

import java.math.BigDecimal;

import com.example.bank.entity.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class TransactionRequest {

    @NotNull(message = "holderId is required")
    private Integer holderId;

    @NotNull(message = "Transaction type is required (withdraw/deposit/transfer)")
    private TransactionType trType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    // Required only when trType is transfer; must be empty for deposit/withdraw
    private Integer receiverId;

    public Integer getHolderId() { return holderId; }
    public void setHolderId(Integer holderId) { this.holderId = holderId; }

    public TransactionType getTrType() { return trType; }
    public void setTrType(TransactionType trType) { this.trType = trType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getReceiverId() { return receiverId; }
    public void setReceiverId(Integer receiverId) { this.receiverId = receiverId; }
}
