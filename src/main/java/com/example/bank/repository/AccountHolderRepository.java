package com.example.bank.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bank.entity.AccountHolder;

import jakarta.persistence.LockModeType;

public interface AccountHolderRepository extends JpaRepository<AccountHolder, Integer> {

    // Locks the row so simultaneous operations cannot corrupt the balance
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AccountHolder a where a.accountHolderId = :id")
    Optional<AccountHolder> findByIdForUpdate(@Param("id") Integer id);
}
