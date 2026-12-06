package com.example.bank.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bank.dto.AccountHolderRequest;
import com.example.bank.dto.AccountHolderUpdateRequest;
import com.example.bank.entity.AccountHolder;
import com.example.bank.exception.BusinessRuleException;
import com.example.bank.exception.ResourceNotFoundException;
import com.example.bank.repository.AccountHolderRepository;

@Service
public class AccountHolderService {

    private final AccountHolderRepository repository;

    public AccountHolderService(AccountHolderRepository repository) {
        this.repository = repository;
    }

    // Add record: opening balance must meet the minimum for the account type
    public AccountHolder addAccountHolder(AccountHolderRequest request) {
        BigDecimal min = request.getAccountType().getMinBalance();
        if (request.getBalance().compareTo(min) < 0) {
            throw new BusinessRuleException("Opening balance for a " + request.getAccountType()
                    + " account must be at least " + min);
        }
        AccountHolder holder = new AccountHolder();
        holder.setAccountHolderName(request.getAccountHolderName());
        holder.setAccountHolderAddress(request.getAccountHolderAddress());
        holder.setBalance(request.getBalance());
        holder.setAccountType(request.getAccountType());
        return repository.save(holder);
    }

    // Retrieve a record by id
    public AccountHolder getAccountHolderById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account holder not found with id: " + id));
    }

    // Retrieve all records
    public List<AccountHolder> getAllAccountHolders() {
        return repository.findAll();
    }

    // Update only name and account type
    @Transactional
    public AccountHolder updateAccountHolder(Integer id, AccountHolderUpdateRequest request) {
        AccountHolder holder = getAccountHolderById(id);

        BigDecimal newMin = request.getAccountType().getMinBalance();
        if (holder.getBalance().compareTo(newMin) < 0) {
            throw new BusinessRuleException("Cannot change to " + request.getAccountType()
                    + ": current balance " + holder.getBalance()
                    + " is below the required minimum " + newMin);
        }
        holder.setAccountHolderName(request.getAccountHolderName());
        holder.setAccountType(request.getAccountType());
        return repository.save(holder);
    }

    // Delete holder; the DB cascades and removes all of the holder's transactions
    @Transactional
    public void deleteAccountHolder(Integer id) {
        AccountHolder holder = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account holder not found with id: " + id));
        repository.delete(holder);
    }
}
