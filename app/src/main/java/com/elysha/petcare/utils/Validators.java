package com.elysha.petcare.utils;

import java.util.regex.Pattern;

/** Pure input validation. Each method returns an error code or OK so UI maps it to a string. */
public final class Validators {
    private Validators() {
    }

    public static final int OK = 0;
    public static final int EMPTY = 1;
    public static final int INVALID = 2;
    public static final int TOO_SHORT = 3;
    public static final int WEAK = 4;
    public static final int MISMATCH = 5;
    public static final int OUT_OF_RANGE = 6;
    public static final int IN_FUTURE = 7;

    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9\\-]+(\\.[A-Za-z0-9\\-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHARS = Pattern.compile("^\\+?[0-9 ()\\-]+$");

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static int name(String name) {
        return isBlank(name) ? EMPTY : OK;
    }

    public static int email(String email) {
        if (isBlank(email)) return EMPTY;
        return EMAIL.matcher(email.trim()).matches() ? OK : INVALID;
    }

    /** Login only checks that something was typed; the server decides if it is right. */
    public static int loginPassword(String password) {
        return password == null || password.isEmpty() ? EMPTY : OK;
    }

    public static int newPassword(String password) {
        if (password == null || password.isEmpty()) return EMPTY;
        if (password.length() < MIN_PASSWORD_LENGTH) return TOO_SHORT;
        boolean letter = false;
        boolean digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit ? OK : WEAK;
    }

    public static int confirmPassword(String password, String confirm) {
        if (confirm == null || confirm.isEmpty()) return EMPTY;
        return confirm.equals(password) ? OK : MISMATCH;
    }

    /** 7–15 digits, optional leading +, spaces, dashes and brackets allowed. */
    public static int phone(String phone) {
        if (isBlank(phone)) return EMPTY;
        String p = phone.trim();
        if (!PHONE_CHARS.matcher(p).matches()) return INVALID;
        int digits = 0;
        for (char c : p.toCharArray()) {
            if (Character.isDigit(c)) digits++;
        }
        return digits >= 7 && digits <= 15 ? OK : INVALID;
    }

    /** Keeps only digits and a leading plus so the SMS intent receives a clean number. */
    public static String normalisePhone(String phone) {
        if (phone == null) return "";
        String p = phone.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (Character.isDigit(c) || (c == '+' && sb.length() == 0)) sb.append(c);
        }
        return sb.toString();
    }

    /** Weight is optional. Blank is OK; otherwise it must be 0 < w <= 500. */
    public static int weight(String text) {
        if (isBlank(text)) return OK;
        try {
            double w = Double.parseDouble(text.trim().replace(',', '.'));
            return w > 0 && w <= 500 ? OK : OUT_OF_RANGE;
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }

    public static Double parseWeight(String text) {
        if (isBlank(text)) return null;
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
