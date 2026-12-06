package com.example.bank.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "account_holder")
public class AccountHolder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "accountholder_id")
    private Integer accountHolderId;

    @Column(name = "account_holder_name", nullable = false, length = 30)
    private String accountHolderName;

    @Column(name = "account_holder_address")
    private String accountHolderAddress;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 10)
    private AccountType accountType;

    public AccountHolder() {}

    public Integer getAccountHolderId() { return accountHolderId; }
    public void setAccountHolderId(Integer accountHolderId) { this.accountHolderId = accountHolderId; }

    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }

    public String getAccountHolderAddress() { return accountHolderAddress; }
    public void setAccountHolderAddress(String accountHolderAddress) { this.accountHolderAddress = accountHolderAddress; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
}
