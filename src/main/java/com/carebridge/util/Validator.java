package com.carebridge.util;

import com.carebridge.exception.ValidationException;

/** Central input validation so every form checks data the same way. */
public final class Validator {

    private Validator() {
    }

    public static String requireText(String value, String field, int maxLength) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        if (text.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters.");
        }
        return text;
    }

    public static String requireName(String value, String field) throws ValidationException {
        String name = requireText(value, field, 100);
        if (!name.matches("[A-Za-z][A-Za-z .'\\-]{1,99}")) {
            throw new ValidationException(field + " can only contain letters, spaces, dots, hyphens and apostrophes.");
        }
        return name;
    }

    public static String requireUsername(String value) throws ValidationException {
        String username = requireText(value, "Username", 30);
        if (!username.matches("[A-Za-z0-9_]{3,30}")) {
            throw new ValidationException("Username must be 3-30 characters: letters, numbers or underscore.");
        }
        return username;
    }

    public static String requirePassword(char[] value) throws ValidationException {
        String password = value == null ? "" : new String(value);
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (password.length() > 50) {
            throw new ValidationException("Password must be at most 50 characters.");
        }
        return password;
    }

    /** Email is optional: returns null when empty. */
    public static String optionalEmail(String value) throws ValidationException {
        String email = value == null ? "" : value.trim();
        if (email.isEmpty()) {
            return null;
        }
        if (email.length() > 100 || !email.matches("[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+")) {
            throw new ValidationException("Please enter a valid email, for example name@hospital.ca.");
        }
        return email;
    }

    public static String requirePhone(String value) throws ValidationException {
        String phone = requireText(value, "Phone", 20);
        if (!phone.matches("[0-9+()\\- ]{7,20}")) {
            throw new ValidationException("Phone can only contain digits, spaces, +, - and brackets (7-20 characters).");
        }
        return phone;
    }

    public static int requireInt(String value, String field, int min, int max) throws ValidationException {
        String text = requireText(value, field, 10);
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
        if (number < min || number > max) {
            throw new ValidationException(field + " must be between " + min + " and " + max + ".");
        }
        return number;
    }

    /** Optional free text, trimmed, null when empty. */
    public static String optionalText(String value, String field, int maxLength) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters.");
        }
        return text;
    }
}
