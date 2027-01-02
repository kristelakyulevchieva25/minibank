package com.minibank.minibank.integration.service;

import com.minibank.minibank.dto.PageResponse;
import com.minibank.minibank.dto.TransactionHistoryFilter;
import com.minibank.minibank.dto.TransactionHistoryItem;
import com.minibank.minibank.entity.*;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import com.minibank.minibank.repository.UserRepository;
import com.minibank.minibank.service.TransactionHistoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class TransactionHistoryQueryTest {

    @Autowired
    private TransactionHistoryService transactionHistoryService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    private Account mine;
    private Account other;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setEmail("history@mail.com");
        user.setPasswordHash("hashed");
        user.setFullName("Test User");
        User owner = userRepository.save(user);
        mine = saveAccount("8000000001", owner);
        other = saveAccount("8000000002", owner);

        saveTransaction(null, mine, TransactionType.DEPOSIT, "100.00", 3);
        saveTransaction(mine, null, TransactionType.WITHDRAWAL, "20.00", 2);
        saveTransaction(other, mine, TransactionType.TRANSFER, "50.00", 1);
        saveTransaction(null, other, TransactionType.DEPOSIT, "70.00", 1);
        saveTransaction(null, mine, TransactionType.DEPOSIT, "10.00", 500);
    }

    @AfterEach
    void cleanUp() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void history_returnsOnlyOwnTransactionsFromLastYear_newestFirst() throws Exception {
        PageResponse<TransactionHistoryItem> result = history(null, null, 0, 10);

        assertEquals(3, result.totalElements());
        assertEquals(TransactionType.TRANSFER, result.items().get(0).type());
        assertEquals("8000000002", result.items().get(0).fromAccountNumber());
        assertEquals(TransactionType.DEPOSIT, result.items().get(2).type());
    }

    @Test
    void history_filtersByType() throws Exception {
        PageResponse<TransactionHistoryItem> result = history(TransactionType.WITHDRAWAL, null, 0, 10);

        assertEquals(1, result.totalElements());
    }

    @Test
    void history_filtersByMinimumAmount() throws Exception {
        PageResponse<TransactionHistoryItem> result = history(null, new BigDecimal("50.00"), 0, 10);

        assertEquals(2, result.totalElements());
    }

    @Test
    void history_isSplitIntoPages() throws Exception {
        PageResponse<TransactionHistoryItem> result = history(null, null, 1, 2);

        assertEquals(1, result.items().size());
        assertEquals(2, result.totalPages());
    }

    private PageResponse<TransactionHistoryItem> history(TransactionType type, BigDecimal minAmount,
                                                         int page, int size) throws Exception {
        TransactionHistoryFilter filter = new TransactionHistoryFilter(null, null, minAmount, null, type);
        return transactionHistoryService.getHistory(mine.getId(), filter, page, size);
    }

    private Account saveAccount(String number, User owner) {
        Account account = new Account();
        account.setAccountNumber(number);
        account.setBalance(new BigDecimal("100.00"));
        account.setType(AccountType.CHECKING);
        account.setStatus(AccountStatus.ACTIVE);
        account.setOwner(owner);
        return accountRepository.save(account);
    }

    private void saveTransaction(Account from, Account to, TransactionType type, String amount, int daysAgo) {
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setType(type);
        transaction.setAmount(new BigDecimal(amount));
        transaction.setStatus(TransactionStatus.SUCCESSFUL);
        transaction.setCreatedAt(Instant.now().minus(Duration.ofDays(daysAgo)));
        transactionRepository.save(transaction);
    }
}