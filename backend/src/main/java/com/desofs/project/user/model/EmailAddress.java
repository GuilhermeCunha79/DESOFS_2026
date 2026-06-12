package com.desofs.project.user.model;

import com.desofs.project.shared.validation.BoundedText;

import java.util.regex.Pattern;

public record EmailAddress(String value) {

    private static final int MAX_LENGTH = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public EmailAddress {
        value = BoundedText.required(value, "Email", MAX_LENGTH);
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Email must be valid");
        }
    }

    public static EmailAddress of(String value) {
        return new EmailAddress(value);
    }
}
