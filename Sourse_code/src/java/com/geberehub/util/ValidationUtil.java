package com.geberehub.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Server-side input validation helpers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s()]{7,20}$");

    public static final Set<String> ALLOWED_ROLES = new HashSet<>(Arrays.asList("BUYER", "FARMER"));
    public static final Set<String> BUYER_TYPES = new HashSet<>(Arrays.asList(
            "INDIVIDUAL", "RESTAURANT", "RETAILER"));
    public static final Set<String> ORDER_STATUSES = new HashSet<>(Arrays.asList(
            "PENDING", "CONFIRMED", "READY", "SHIPPED", "DELIVERED", "CANCELLED"));
    public static final Set<String> PAYMENT_METHODS = new HashSet<>(Arrays.asList(
            "CASH", "BANK_TRANSFER", "MOBILE_MONEY"));
    public static final Set<String> PAYMENT_STATUSES = new HashSet<>(Arrays.asList(
            "UNPAID", "PAID", "REFUNDED"));
    public static final Set<String> PRODUCT_STATUSES = new HashSet<>(Arrays.asList(
            "AVAILABLE", "SOLD_OUT", "INACTIVE"));
    public static final Set<String> ALLOWED_UNITS = new HashSet<>(Arrays.asList(
            "kg", "g", "quintal", "liter", "crate", "dozen", "bunch", "piece", "sack"));

    private ValidationUtil() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 150 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return true; // optional unless explicitly required
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }

    public static LocalDate parseIsoDate(String dateStr) {
        if (isBlank(dateStr)) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static Double parseNonNegativeDouble(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            double d = Double.parseDouble(value.trim());
            if (Double.isNaN(d) || Double.isInfinite(d) || d < 0) {
                return null;
            }
            return d;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parsePositiveDouble(String value) {
        Double d = parseNonNegativeDouble(value);
        return (d != null && d > 0) ? d : null;
    }

    public static Integer parsePositiveInt(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            int i = Integer.parseInt(value.trim());
            return i > 0 ? i : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
