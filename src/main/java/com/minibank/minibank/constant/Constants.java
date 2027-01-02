package com.minibank.minibank.constant;

import java.math.BigDecimal;

/**
 * Values that are used in more than one place.
 */
public final class Constants {

    /** The number of the very first account. Every next account gets the biggest number + 1. */
    public static final long FIRST_ACCOUNT_NUMBER = 1_000_000_000L;

    /** How many years back the transaction history goes. */
    public static final int HISTORY_MAX_YEARS = 1;

    /** The biggest number of transactions on one page. */
    public static final int MAX_PAGE_SIZE = 50;

    /** The biggest amount that the database can keep. */
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999999999.99");

    /** The time zone used to turn a date into a moment in time. */
    public static final String BANK_TIME_ZONE = "Europe/Sofia";

    /** After this many wrong passwords the user is locked. */
    public static final int MAX_FAILED_LOGINS = 5;

    /** How long the user stays locked. */
    public static final int LOCK_MINUTES = 15;

    private Constants() {
    }
}