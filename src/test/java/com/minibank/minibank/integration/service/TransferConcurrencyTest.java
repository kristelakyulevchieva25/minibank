package com.minibank.minibank.integration.service;

import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import com.minibank.minibank.repository.UserRepository;
import com.minibank.minibank.service.TransactionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TransferConcurrencyTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    private Account first;
    private Account second;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setEmail("concurrency@mail.com");
        user.setPasswordHash("hashed");
        user.setFullName("Test User");
        User owner = userRepository.save(user);
        first = saveAccount("9000000001", owner);
        second = saveAccount("9000000002", owner);
    }

    @AfterEach
    void cleanUp() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void transfer_whenTwoRunAtTheSameTime_onlyOneSucceeds() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            results.add(executor.submit(() -> {
                start.await();
                try {
                    transactionService.transfer(first.getId(), second.getAccountNumber(), new BigDecimal("80.00"));
                    return true;
                } catch (InsufficientFundsException e) {
                    return false;
                }
            }));
        }
        start.countDown();

        int successful = 0;
        for (Future<Boolean> result : results) {
            if (result.get(10, TimeUnit.SECONDS)) {
                successful++;
            }
        }
        executor.shutdown();

        assertEquals(1, successful);
        assertBalance("20.00", first);
        assertBalance("180.00", second);
    }

    @Test
    void transfer_whenOppositeTransfersRunTogether_noMoneyIsLost() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Future<?>> results = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            results.add(executor.submit(() ->
                    transactionService.transfer(first.getId(), second.getAccountNumber(), BigDecimal.ONE)));
            results.add(executor.submit(() ->
                    transactionService.transfer(second.getId(), first.getAccountNumber(), BigDecimal.ONE)));
        }
        for (Future<?> result : results) {
            result.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertBalance("100.00", first);
        assertBalance("100.00", second);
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

    private void assertBalance(String expected, Account account) {
        BigDecimal balance = accountRepository.findById(account.getId()).orElseThrow().getBalance();
        assertEquals(0, new BigDecimal(expected).compareTo(balance));
    }
}