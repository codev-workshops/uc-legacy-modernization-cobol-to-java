package com.carddemo.account.exception;

import java.util.Collections;
import java.util.List;

public class AccountValidationException extends RuntimeException {

    private final List<String> errors;

    public AccountValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }

    public AccountValidationException(List<String> errors) {
        super(errors.isEmpty() ? "Validation error" : errors.get(0));
        this.errors = Collections.unmodifiableList(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
