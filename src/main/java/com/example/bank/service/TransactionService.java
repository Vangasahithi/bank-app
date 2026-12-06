package com.example.bank.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bank.dto.TransactionRequest;
import com.example.bank.dto.TransactionResponse;
import com.example.bank.entity.AccountHolder;
import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;
import com.example.bank.exception.BusinessRuleException;
import com.example.bank.exception.ResourceNotFoundException;
import com.example.bank.repository.AccountHolderRepository;
import com.example.bank.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountHolderRepository accountHolderRepository;
    private final int maxTransactions;
    private final int windowMinutes;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountHolderRepository accountHolderRepository,
                              @Value("${bank.rules.max-transactions:3}") int maxTransactions,
                              @Value("${bank.rules.window-minutes:5}") int windowMinutes) {
        this.transactionRepository = transactionRepository;
        this.accountHolderRepository = accountHolderRepository;
        this.maxTransactions = maxTransactions;
        this.windowMinutes = windowMinutes;
    }

    // Add record: validates, enforces limits, updates balance(s), saves the transaction
    @Transactional
    public TransactionResponse addTransaction(TransactionRequest request) {
        TransactionType type = request.getTrType();
        Integer holderId = request.getHolderId();
        Integer receiverId = request.getReceiverId();
        BigDecimal amount = request.getAmount();

        validateReceiverField(type, holderId, receiverId);

        // Load and lock the account(s). For transfers, lock in ascending id order to avoid deadlocks.
        AccountHolder holder;
        AccountHolder receiver = null;
        if (type == TransactionType.TRANSFER) {
            if (holderId < receiverId) {
                holder = lockHolder(holderId, "Account holder");
                receiver = lockHolder(receiverId, "Receiver account holder");
            } else {
                receiver = lockHolder(receiverId, "Receiver account holder");
                holder = lockHolder(holderId, "Account holder");
            }
        } else {
            holder = lockHolder(holderId, "Account holder");
        }

        LocalDateTime now = LocalDateTime.now();
        checkTransactionCountLimit(holderId, now);
        checkDailyLimit(holderId, type, amount, now);

        if (type == TransactionType.DEPOSIT) {
            holder.setBalance(holder.getBalance().add(amount));
        } else {
            // WITHDRAW and TRANSFER both reduce the holder's balance
            BigDecimal newBalance = holder.getBalance().subtract(amount);
            checkMinimumBalance(holder, newBalance, type);
            holder.setBalance(newBalance);

            if (type == TransactionType.TRANSFER) {
                receiver.setBalance(receiver.getBalance().add(amount));
                accountHolderRepository.save(receiver);
            }
        }
        accountHolderRepository.save(holder);

        Transaction tr = new Transaction();
        tr.setTrType(type);
        tr.setAmount(amount);
        tr.setAccountHolder(holder);
        tr.setReceiver(receiver);      // null for deposit and withdraw
        tr.setTimeStamp(now);
        Transaction saved = transactionRepository.save(tr);

        return toResponse(saved, holder.getBalance());
    }

    // Retrieve a record by tr_id
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Integer trId) {
        Transaction tr = transactionRepository.findById(trId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + trId));
        return toResponse(tr, tr.getAccountHolder().getBalance());
    }

    // Retrieve all records
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(t -> toResponse(t, t.getAccountHolder().getBalance()))
                .toList();
    }

    // ---------- rules ----------

    private void validateReceiverField(TransactionType type, Integer holderId, Integer receiverId) {
        if (type == TransactionType.TRANSFER) {
            if (receiverId == null) {
                throw new BusinessRuleException("receiverId is required for a transfer");
            }
            if (receiverId.equals(holderId)) {
                throw new BusinessRuleException("Self transfer is not allowed");
            }
        } else if (receiverId != null) {
            throw new BusinessRuleException("receiverId must be empty for "
                    + type.name().toLowerCase() + " transactions");
        }
    }

    private AccountHolder lockHolder(Integer id, String role) {
        return accountHolderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(role + " not found with id: " + id));
    }

    // At most N transactions (sent or received) in any rolling window of M minutes
    private void checkTransactionCountLimit(Integer holderId, LocalDateTime now) {
        LocalDateTime since = now.minusMinutes(windowMinutes);
        List<LocalDateTime> recent = transactionRepository.findTimestampsInvolving(holderId, since);

        if (recent.size() >= maxTransactions) {
            LocalDateTime allowedAt = recent.get(recent.size() - maxTransactions).plusMinutes(windowMinutes);
            long seconds = Duration.between(now, allowedAt).toSeconds() + 1;
            throw new BusinessRuleException("Transaction limit reached: only " + maxTransactions
                    + " transactions are allowed per " + windowMinutes
                    + " minutes. Please try again in " + seconds + " seconds.");
        }
    }

    // Total per calendar day (server time) for this holder and transaction type
    private void checkDailyLimit(Integer holderId, TransactionType type, BigDecimal amount, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        BigDecimal usedToday = transactionRepository.sumAmountForPeriod(
                holderId, type, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        if (usedToday == null) {
            usedToday = BigDecimal.ZERO;
        }
        BigDecimal limit = type.getDailyLimit();
        if (usedToday.add(amount).compareTo(limit) > 0) {
            BigDecimal remaining = limit.subtract(usedToday).max(BigDecimal.ZERO);
            throw new BusinessRuleException("Daily " + type.name().toLowerCase() + " limit of "
                    + limit.toPlainString() + " exceeded. Already used today: "
                    + usedToday.toPlainString() + ", remaining: " + remaining.toPlainString());
        }
    }

    private void checkMinimumBalance(AccountHolder holder, BigDecimal newBalance, TransactionType type) {
        BigDecimal min = holder.getAccountType().getMinBalance();
        if (newBalance.compareTo(min) < 0) {
            throw new BusinessRuleException(type.name().toLowerCase() + " denied: balance cannot fall below "
                    + min + " for a " + holder.getAccountType()
                    + " account. Current balance: " + holder.getBalance());
        }
    }

    private TransactionResponse toResponse(Transaction tr, BigDecimal balance) {
        Integer receiverId = tr.getReceiver() == null ? null : tr.getReceiver().getAccountHolderId();
        return new TransactionResponse(tr.getTrId(), tr.getTrType(), tr.getAmount(),
                tr.getAccountHolder().getAccountHolderId(), receiverId, tr.getTimeStamp(), balance);
    }
}
