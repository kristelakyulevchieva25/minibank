package com.minibank.minibank.repository;

import com.minibank.minibank.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findTopByOrderByAccountNumberDesc();

    boolean existsByIdAndOwnerId(Long id, Long ownerId);

    List<Account> findByOwnerIdOrderById(Long ownerId);

    /**
     * Finds only the id of an account by its number. The account itself is not loaded,
     * so it can be locked and read fresh afterwards.
     */
    @Query("select a.id from Account a where a.accountNumber = :accountNumber")
    Optional<Long> findIdByAccountNumber(@Param("accountNumber") String accountNumber);

    /**
     * Finds an account and locks its row in the database until the current transaction ends.
     * A second request for the same account waits, so two operations cannot read the same old balance.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
}