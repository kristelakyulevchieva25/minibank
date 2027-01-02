package com.minibank.minibank.service;

import com.minibank.minibank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Decides who can use an account.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountAccessService {

    private final AccountRepository accountRepository;

    /**
     * Checks if the user can use the account. A missing account is let through for a logged in user,
     * so the answer is 404.
     *
     * @param accountId the id from the address
     * @param userId    the id of the logged in user
     * @return false if there is no logged in user, the account belongs to someone else or cannot be checked
     */
    public boolean canUse(String accountId, String userId) {
        log.info("Checking access of user {} to account {}", userId, accountId);
        try {
            // without a login the name is not a number, so this fails and access is denied
            Long user = Long.valueOf(userId);
            Long account = Long.valueOf(accountId);
            return !accountRepository.existsById(account)
                    || accountRepository.existsByIdAndOwnerId(account, user);
        } catch (Exception e) {
            log.warn("Access to account {} denied", accountId, e);
            return false;
        }
    }
}