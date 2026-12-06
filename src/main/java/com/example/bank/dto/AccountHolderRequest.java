package com.example.bank.dto;

import java.math.BigDecimal;

import com.example.bank.entity.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AccountHolderRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 30, message = "Name must be at most 30 characters")
    private String accountHolderName;

    private String accountHolderAddress;

    @NotNull(message = "Opening balance is required")
    private BigDecimal balance;

    @NotNull(message = "Account type is required (savings/current)")
    private AccountType accountType;

    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }

    public String getAccountHolderAddress() { return accountHolderAddress; }
    public void setAccountHolderAddress(String accountHolderAddress) { this.accountHolderAddress = accountHolderAddress; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
}
