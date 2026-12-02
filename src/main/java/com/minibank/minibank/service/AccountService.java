package com.minibank.minibank.service;

import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.exception.AccountServiceException;
/**
 * Business logic for working with bank accounts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    /**
     * Creates a new account with a unique account number, zero balance and ACTIVE status.
     *
     * @param request the request containing the account type
     * @return the created account
     * @throws DataAccessException if the account cannot be saved
     */
    public AccountResponse createAccount(CreateAccountRequest request) throws DataAccessException {
        try {
            Account account = new Account();
            account.setAccountNumber(generateAccountNumber());
            account.setBalance(BigDecimal.ZERO);
            account.setType(request.type());
            account.setStatus(AccountStatus.ACTIVE);
            Account savedAccount = accountRepository.save(account);
            log.info("Account {} created with type {}", savedAccount.getAccountNumber(), savedAccount.getType());
            return AccountResponse.from(savedAccount);
        } catch (DataAccessException e) {
            log.error("Database error while creating account of type {}", request.type(), e);
            throw e;
        }
    }

    /**
     * Finds an account by its id.
     *
     * @param id the id of the account
     * @return the found account
     * @throws AccountNotFoundException if no account with this id exists
     */
    public AccountResponse getAccount(Long id) throws AccountNotFoundException {
        try {
            Account account = accountRepository.findById(id)
                    .orElseThrow(() -> new AccountNotFoundException(id));
            return AccountResponse.from(account);
        } catch (AccountNotFoundException e) {
            log.warn("Account with id {} not found", id);
            throw e;
        }
    }

    /**
     * Returns all accounts.
     *
     * @return the list of all accounts
     * @throws DataAccessException if the accounts cannot be read
     */
    public List<AccountResponse> listAccounts() throws DataAccessException {
        try {
            return accountRepository.findAll().stream()
                    .map(AccountResponse::from)
                    .toList();
        } catch (DataAccessException e) {
            log.error("Database error while listing accounts", e);
            throw e;
        }
    }

    /**
     * Generates the next account number: the biggest existing number plus 1.
     * If there are no accounts yet, the first number from {@link Constants#FIRST_ACCOUNT_NUMBER} is used.
     *
     * @return the new account number
     * @throws AccountServiceException if the number cannot be generated
     */
    private String generateAccountNumber() {
        log.info("Generating a new account number");
        try {
            long nextNumber = accountRepository.findTopByOrderByAccountNumberDesc()
                    .map(account -> Long.parseLong(account.getAccountNumber()) + 1)
                    .orElse(Constants.FIRST_ACCOUNT_NUMBER);
            return String.valueOf(nextNumber);
        } catch (DataAccessException e) {
            log.error("Database error while generating account number", e);
            throw new AccountServiceException("Could not generate account number", e);
        } catch (Exception e) {
            log.error("Unexpected error while generating account number", e);
            throw new AccountServiceException("Unexpected error while generating account number", e);
        }
    }
}