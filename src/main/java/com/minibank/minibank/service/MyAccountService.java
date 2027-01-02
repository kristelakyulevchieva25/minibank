package com.minibank.minibank.service;

import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for the accounts of the logged in user.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MyAccountService {

    private final AccountRepository accountRepository;

    /**
     * Returns the accounts of one user.
     *
     * @param userId the id of the user
     * @return the accounts of the user
     * @throws AccountServiceException if the accounts cannot be read
     */
    public List<AccountResponse> listAccounts(Long userId) throws AccountServiceException {
        log.info("Listing accounts of user {}", userId);
        try {
            return accountRepository.findByOwnerIdOrderById(userId).stream()
                    .map(AccountResponse::from)
                    .toList();
        } catch (DataAccessException e) {
            log.error("Database error while listing accounts of user {}", userId, e);
            throw new AccountServiceException("Could not list accounts", e);
        } catch (Exception e) {
            log.error("Unexpected error while listing accounts of user {}", userId, e);
            throw new AccountServiceException("Unexpected error while listing accounts", e);
        }
    }
}