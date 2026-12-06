package com.example.bank.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bank.dto.AccountHolderRequest;
import com.example.bank.dto.AccountHolderUpdateRequest;
import com.example.bank.entity.AccountHolder;
import com.example.bank.service.AccountHolderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/account-holders")
public class AccountHolderController {

    private final AccountHolderService service;

    public AccountHolderController(AccountHolderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AccountHolder> add(@Valid @RequestBody AccountHolderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addAccountHolder(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountHolder> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getAccountHolderById(id));
    }

    @GetMapping
    public ResponseEntity<List<AccountHolder>> getAll() {
        return ResponseEntity.ok(service.getAllAccountHolders());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountHolder> update(@PathVariable Integer id,
                                                @Valid @RequestBody AccountHolderUpdateRequest request) {
        return ResponseEntity.ok(service.updateAccountHolder(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteAccountHolder(id);
        return ResponseEntity.noContent().build();
    }
}
