package com.example.bank.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    // Total amount this holder has initiated for a type within [start, end)
    @Query("select sum(t.amount) from Transaction t "
         + "where t.accountHolder.accountHolderId = :holderId "
         + "and t.trType = :type "
         + "and t.timeStamp >= :start and t.timeStamp < :end")
    BigDecimal sumAmountForPeriod(@Param("holderId") Integer holderId,
                                  @Param("type") TransactionType type,
                                  @Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);

    // Timestamps (oldest first) of transactions involving this holder as sender OR receiver
    @Query("select t.timeStamp from Transaction t left join t.receiver r "
         + "where (t.accountHolder.accountHolderId = :holderId or r.accountHolderId = :holderId) "
         + "and t.timeStamp > :since "
         + "order by t.timeStamp asc")
    List<LocalDateTime> findTimestampsInvolving(@Param("holderId") Integer holderId,
                                                @Param("since") LocalDateTime since);
}
