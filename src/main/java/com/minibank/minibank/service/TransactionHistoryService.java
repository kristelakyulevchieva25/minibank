package com.minibank.minibank.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.PageResponse;
import com.minibank.minibank.dto.TransactionHistoryFilter;
import com.minibank.minibank.dto.TransactionHistoryItem;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Business logic for the transaction history.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionHistoryService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Returns one page of the history of an account. The history goes at most one year back.
     *
     * @param accountId the id of the account
     * @param filter    the optional filters
     * @param page      the page number, starting from 0
     * @param size      the number of transactions on a page
     * @return the page with the transactions, newest first
     * @throws AccountNotFoundException if the account does not exist
     * @throws AccountServiceException  if the history cannot be read
     */
    public PageResponse<TransactionHistoryItem> getHistory(Long accountId, TransactionHistoryFilter filter,
                                                           int page, int size)
            throws AccountNotFoundException, AccountServiceException {
        log.info("Getting history of account {}", accountId);
        checkAccountExists(accountId);
        try {
            ZoneId zone = ZoneId.of(Constants.BANK_TIME_ZONE);
            LocalDate today = LocalDate.now(zone);
            LocalDate oldest = today.minusYears(Constants.HISTORY_MAX_YEARS);
            LocalDate from = filter.from() == null || filter.from().isBefore(oldest) ? oldest : filter.from();
            LocalDate to = filter.to() == null ? today : filter.to();

            Instant start = from.atStartOfDay(zone).toInstant();
            Instant end = to.plusDays(1).atStartOfDay(zone).toInstant();
            BigDecimal minAmount = filter.minAmount() == null ? BigDecimal.ZERO : filter.minAmount();
            BigDecimal maxAmount = filter.maxAmount() == null ? Constants.MAX_AMOUNT : filter.maxAmount();
            List<TransactionType> types = filter.type() == null
                    ? List.of(TransactionType.values())
                    : List.of(filter.type());

            int safePage = Math.max(page, 0);
            int safeSize = Math.min(Math.max(size, 1), Constants.MAX_PAGE_SIZE);

            return PageResponse.from(transactionRepository.findHistory(
                    accountId, start, end, minAmount, maxAmount, types, PageRequest.of(safePage, safeSize)));
        } catch (DataAccessException e) {
            log.error("Database error while getting history of account {}", accountId, e);
            throw new AccountServiceException("Could not get history of account " + accountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting history of account {}", accountId, e);
            throw new AccountServiceException("Unexpected error while getting history of account " + accountId, e);
        }
    }

    private void checkAccountExists(Long accountId) throws AccountNotFoundException, AccountServiceException {
        log.info("Checking that account {} exists", accountId);
        boolean exists;
        try {
            exists = accountRepository.existsById(accountId);
        } catch (DataAccessException e) {
            log.error("Database error while checking account {}", accountId, e);
            throw new AccountServiceException("Could not check account " + accountId, e);
        } catch (Exception e) {
            log.error("Unexpected error while checking account {}", accountId, e);
            throw new AccountServiceException("Unexpected error while checking account " + accountId, e);
        }
        if (!exists) {
            log.warn("Account with id {} not found", accountId);
            throw new AccountNotFoundException(accountId);
        }
    }
}