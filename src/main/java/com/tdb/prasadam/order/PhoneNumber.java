package com.tdb.prasadam.order;

/** Indian mobile numbers. However a number is typed, it is stored as its last 10 digits, so equal numbers match. */
final class PhoneNumber {

    /** Optional +91, 91 or 0, then 10 digits starting with 6-9; single spaces or dashes are allowed in between. */
    static final String PATTERN = "(?:(?:\\+?91|0)[ -]?)?[6-9](?:[ -]?[0-9]){9}";

    static final String MESSAGE = "must be a 10-digit Indian mobile number";

    private PhoneNumber() {}

    static String normalise(String phone) {
        String digits = phone.replaceAll("[^0-9]", "");
        return digits.substring(digits.length() - 10);
    }
}
