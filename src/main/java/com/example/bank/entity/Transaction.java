package com.example.bank.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transaction")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tr_id")
    private Integer trId;

    // Stored as VARCHAR (not a MySQL ENUM) so new values can be added without altering the column
    @Enumerated(EnumType.STRING)
    @Column(name = "tr_type", nullable = false, length = 10, columnDefinition = "VARCHAR(10)")
    private TransactionType trType;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    // Date and time of the transaction (column default is NULL; the service sets it)
    @Column(name = "time_stamp", nullable = true)
    private LocalDateTime timeStamp;

    // holder_id is a foreign key to account_holder.accountholder_id with ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "holder_id", nullable = false,
                referencedColumnName = "accountholder_id",
                foreignKey = @ForeignKey(name = "fk_transaction_holder"))
    private AccountHolder accountHolder;

    // Only set for TRANSFER; NULL for deposit and withdraw
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "receiver_id", nullable = true,
                referencedColumnName = "accountholder_id",
                foreignKey = @ForeignKey(name = "fk_transaction_receiver"))
    private AccountHolder receiver;

    public Transaction() {}

    public Integer getTrId() { return trId; }
    public void setTrId(Integer trId) { this.trId = trId; }

    public TransactionType getTrType() { return trType; }
    public void setTrType(TransactionType trType) { this.trType = trType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getTimeStamp() { return timeStamp; }
    public void setTimeStamp(LocalDateTime timeStamp) { this.timeStamp = timeStamp; }

    public AccountHolder getAccountHolder() { return accountHolder; }
    public void setAccountHolder(AccountHolder accountHolder) { this.accountHolder = accountHolder; }

    public AccountHolder getReceiver() { return receiver; }
    public void setReceiver(AccountHolder receiver) { this.receiver = receiver; }
}
