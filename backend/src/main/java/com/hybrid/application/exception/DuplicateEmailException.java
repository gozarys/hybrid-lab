package com.hybrid.application.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(Throwable cause) {
        super("An account already uses this email address.", cause);
    }
}
