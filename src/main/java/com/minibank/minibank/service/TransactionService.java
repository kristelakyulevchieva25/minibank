package com.minibank.minibank.service;

import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.Transaction;
import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotActiveException;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.exception.SameAccountException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Business logic for deposits, withdrawals and transfers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Adds money to an account and saves a DEPOSIT transaction.
     *
     * @param accountId the id of the account
     * @param amount    the amount to add, bigger than zero
     * @return the saved transaction with the new balance
     * @throws AccountNotFoundException  if the account does not exist
     * @throws AccountNotActiveException if the account is not active or is frozen
     * @throws AccountServiceException   if the deposit cannot be saved
     */
    @Transactional
    public TransactionResponse deposit(Long accountId, BigDecimal amount)
            throws AccountNotFoundException, AccountNotActiveException, AccountServiceException {
        log.info("Depositing {} to account {}", amount, accountId);
        try {
            Account account = findActiveAccountForUpdate(accountId);
            account.setBalance(account.getBalance().add(amount));
            accountRepository.save(account);
            Transaction saved = transactionRepository.save(
                    buildTransaction(null, account, amount, TransactionType.DEPOSIT));
            log.info("Deposited {} to account {}, new balance {}", amount, accountId, account.getBalance());
            return TransactionResponse.from(saved, account.getBalance());
        } catch (AccountServiceException e) {
            // already our own exception, pass it on unchanged
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while depositing to account {}", accountId, e);
            throw new AccountServiceException("Could not deposit to account " + accountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while depositing to account {}", accountId, e);
            throw new AccountServiceException("Unexpected error while depositing to account " + accountId, e);
        }
    }

    /**
     * Takes money from an account and saves a WITHDRAWAL transaction.
     *
     * @param accountId the id of the account
     * @param amount    the amount to take, bigger than zero
     * @return the saved transaction with the new balance
     * @throws AccountNotFoundException   if the account does not exist
     * @throws AccountNotActiveException  if the account is not active or is frozen
     * @throws InsufficientFundsException if the balance is smaller than the amount
     * @throws AccountServiceException    if the withdrawal cannot be saved
     */
    @Transactional
    public TransactionResponse withdraw(Long accountId, BigDecimal amount)
            throws AccountNotFoundException, AccountNotActiveException,
            InsufficientFundsException, AccountServiceException {
        log.info("Withdrawing {} from account {}", amount, accountId);
        try {
            Account account = findActiveAccountForUpdate(accountId);
            checkFunds(account, amount);
            account.setBalance(account.getBalance().subtract(amount));
            accountRepository.save(account);
            Transaction saved = transactionRepository.save(
                    buildTransaction(account, null, amount, TransactionType.WITHDRAWAL));
            log.info("Withdrew {} from account {}, new balance {}", amount, accountId, account.getBalance());
            return TransactionResponse.from(saved, account.getBalance());
        } catch (AccountServiceException e) {
            // already our own exception, pass it on unchanged
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while withdrawing from account {}", accountId, e);
            throw new AccountServiceException("Could not withdraw from account " + accountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while withdrawing from account {}", accountId, e);
            throw new AccountServiceException("Unexpected error while withdrawing from account " + accountId, e);
        }
    }

    /**
     * Moves money from one account to another and saves a TRANSFER transaction.
     * Both changes happen in one database transaction.
     *
     * @param fromAccountId   the id of the account that sends the money
     * @param toAccountNumber the number of the account that receives the money
     * @param amount          the amount to move, bigger than zero
     * @return the saved transaction with the new balance of the sending account
     * @throws AccountNotFoundException   if one of the accounts does not exist
     * @throws AccountNotActiveException  if one of the accounts is not active or is frozen
     * @throws InsufficientFundsException if the balance is smaller than the amount
     * @throws SameAccountException       if both accounts are the same
     * @throws AccountServiceException    if the transfer cannot be saved
     */
    @Transactional
    public TransactionResponse transfer(Long fromAccountId, String toAccountNumber, BigDecimal amount)
            throws AccountNotFoundException, AccountNotActiveException,
            InsufficientFundsException, SameAccountException, AccountServiceException {
        log.info("Transferring {} from account {} to account number {}", amount, fromAccountId, toAccountNumber);
        try {
            Long toAccountId = findAccountId(toAccountNumber);
            if (toAccountId.equals(fromAccountId)) {
                log.warn("Transfer to the same account {} rejected", fromAccountId);
                throw new SameAccountException();
            }
            // always lock the smaller id first, so two opposite transfers cannot block each other
            Account first = findActiveAccountForUpdate(Math.min(fromAccountId, toAccountId));
            Account second = findActiveAccountForUpdate(Math.max(fromAccountId, toAccountId));
            Account from = fromAccountId < toAccountId ? first : second;
            Account to = fromAccountId < toAccountId ? second : first;
            checkFunds(from, amount);
            from.setBalance(from.getBalance().subtract(amount));
            to.setBalance(to.getBalance().add(amount));
            accountRepository.save(from);
            accountRepository.save(to);
            Transaction saved = transactionRepository.save(
                    buildTransaction(from, to, amount, TransactionType.TRANSFER));
            log.info("Transferred {} from account {} to account {}", amount, fromAccountId, toAccountId);
            return TransactionResponse.from(saved, from.getBalance());
        } catch (AccountServiceException e) {
            // already our own exception, pass it on unchanged
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while transferring from account {}", fromAccountId, e);
            throw new AccountServiceException("Could not transfer from account " + fromAccountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while transferring from account {}", fromAccountId, e);
            throw new AccountServiceException("Unexpected error while transferring from account " + fromAccountId, e);
        }
    }

    /**
     * Finds the id of an account by its number.
     *
     * @param accountNumber the number of the account
     * @return the id of the account
     * @throws AccountNotFoundException if the account does not exist
     * @throws AccountServiceException  if the account cannot be read
     */
    private Long findAccountId(String accountNumber)
            throws AccountNotFoundException, AccountServiceException {
        log.info("Looking for account with number {}", accountNumber);
        Optional<Long> id;
        try {
            id = accountRepository.findIdByAccountNumber(accountNumber);
        } catch (DataAccessException e) {
            log.error("Database error while getting account with number {}", accountNumber, e);
            throw new AccountServiceException("Could not get account with number " + accountNumber, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting account with number {}", accountNumber, e);
            throw new AccountServiceException("Unexpected error while getting account with number " + accountNumber, e);
        }
        if (id.isEmpty()) {
            log.warn("Account with number {} not found", accountNumber);
            throw new AccountNotFoundException(accountNumber);
        }
        return id.get();
    }

    /**
     * Checks that the account has enough money.
     *
     * @param account the account that pays
     * @param amount  the needed amount
     * @throws InsufficientFundsException if the balance is smaller than the amount
     */
    private void checkFunds(Account account, BigDecimal amount) throws InsufficientFundsException {
        log.info("Checking funds of account {}", account.getId());
        if (account.getBalance().compareTo(amount) < 0) {
            log.warn("Account {} has insufficient funds for {}", account.getId(), amount);
            throw new InsufficientFundsException(account.getId());
        }
    }

    /**
     * Finds an account, locks it and checks that it can be used.
     *
     * @param accountId the id of the account
     * @return the locked account
     * @throws AccountNotFoundException  if the account does not exist
     * @throws AccountNotActiveException if the account is not active or is frozen
     * @throws AccountServiceException   if the account cannot be read
     */
    private Account findActiveAccountForUpdate(Long accountId)
            throws AccountNotFoundException, AccountNotActiveException, AccountServiceException {
        log.info("Looking for active account with id {}", accountId);
        Optional<Account> account;
        try {
            account = accountRepository.findByIdForUpdate(accountId);
        } catch (DataAccessException e) {
            log.error("Database error while getting account with id {}", accountId, e);
            throw new AccountServiceException("Could not get account with id " + accountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting account with id {}", accountId, e);
            throw new AccountServiceException("Unexpected error while getting account with id " + accountId, e);
        }
        if (account.isEmpty()) {
            log.warn("Account with id {} not found", accountId);
            throw new AccountNotFoundException(accountId);
        }
        Account found = account.get();
        if (found.getStatus() != AccountStatus.ACTIVE || found.isFrozen()) {
            log.warn("Account {} is not active or is frozen", accountId);
            throw new AccountNotActiveException(accountId);
        }
        return found;
    }

    /**
     * Creates a successful transaction. A deposit has only a target account, a withdrawal only a source account,
     * a transfer has both.
     */
    private Transaction buildTransaction(Account from, Account to, BigDecimal amount, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setStatus(TransactionStatus.SUCCESSFUL);
        return transaction;
    }
}