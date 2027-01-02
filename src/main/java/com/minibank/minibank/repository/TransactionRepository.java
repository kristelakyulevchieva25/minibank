package com.minibank.minibank.repository;

import com.minibank.minibank.dto.TransactionHistoryItem;
import com.minibank.minibank.entity.Transaction;
import com.minibank.minibank.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Returns one page of the transactions of an account, newest first. Only the needed fields are read.
     */
    @Query(value = """
            select new com.minibank.minibank.dto.TransactionHistoryItem(
                t.id, t.type, t.status, t.amount, t.createdAt, f.accountNumber, r.accountNumber)
            from Transaction t
            left join t.fromAccount f
            left join t.toAccount r
            where (f.id = :accountId or r.id = :accountId)
              and t.createdAt >= :start and t.createdAt < :end
              and t.amount >= :minAmount and t.amount <= :maxAmount
              and t.type in :types
            order by t.createdAt desc, t.id desc
            """,
            countQuery = """
            select count(t) from Transaction t
            where (t.fromAccount.id = :accountId or t.toAccount.id = :accountId)
              and t.createdAt >= :start and t.createdAt < :end
              and t.amount >= :minAmount and t.amount <= :maxAmount
              and t.type in :types
            """)
    Page<TransactionHistoryItem> findHistory(@Param("accountId") Long accountId,
                                             @Param("start") Instant start,
                                             @Param("end") Instant end,
                                             @Param("minAmount") BigDecimal minAmount,
                                             @Param("maxAmount") BigDecimal maxAmount,
                                             @Param("types") Collection<TransactionType> types,
                                             Pageable pageable);
}