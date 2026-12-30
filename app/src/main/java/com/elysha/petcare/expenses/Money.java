package com.elysha.petcare.expenses;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/** Amounts as whole numbers of the smallest unit of a currency. */
public final class Money {
    /** Offered in the form. The device's own currency is put first. */
    public static final String[] CURRENCIES = {"MMK", "THB", "USD", "EUR", "GBP", "SGD", "MYR", "JPY", "AUD", "CAD", "INR", "CNY"};
    /** One thousand million, in whole currency units. */
    static final long MAX_UNITS = 1_000_000_000L;

    public static final int OK = 0;
    public static final int EMPTY = 1;
    public static final int INVALID = 2;
    public static final int NOT_POSITIVE = 3;
    public static final int TOO_LARGE = 4;

    private Money() {
    }

    static int digits(String currency) {
        try {
            return Math.max(0, Currency.getInstance(currency).getDefaultFractionDigits());
        } catch (IllegalArgumentException | NullPointerException e) {
            return 2;
        }
    }

    /** Why a typed amount can't be used, or OK. More decimals than the currency has are refused, not rounded. */
    public static int validate(String text, String currency) {
        if (text == null || text.trim().isEmpty()) return EMPTY;
        BigDecimal v;
        try {
            v = new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return INVALID;
        }
        if (v.signum() <= 0) return NOT_POSITIVE;
        if (v.compareTo(BigDecimal.valueOf(MAX_UNITS)) > 0) return TOO_LARGE;
        return v.stripTrailingZeros().scale() > digits(currency) ? INVALID : OK;
    }

    /** Only for text that passed {@link #validate}. */
    public static long parse(String text, String currency) {
        return new BigDecimal(text.trim().replace(',', '.')).movePointRight(digits(currency)).setScale(0, RoundingMode.UNNECESSARY).longValueExact();
    }

    /** For the form field: plain digits, no grouping. */
    public static String plain(long minor, String currency) {
        return BigDecimal.valueOf(minor, digits(currency)).toPlainString();
    }

    public static String format(long minor, String currency, Locale locale) {
        NumberFormat f = NumberFormat.getCurrencyInstance(locale);
        int digits = digits(currency);
        try {
            f.setCurrency(Currency.getInstance(currency));
        } catch (IllegalArgumentException | NullPointerException e) {
            return plain(minor, currency) + " " + currency;
        }
        f.setMinimumFractionDigits(digits);
        f.setMaximumFractionDigits(digits);
        return f.format(BigDecimal.valueOf(minor, digits));
    }

    public static String format(long minor, String currency) {
        return format(minor, currency, Locale.getDefault());
    }
}
