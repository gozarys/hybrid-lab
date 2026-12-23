package com.hybrid.application.exception;

public class DuplicateWeeklyPlanException extends RuntimeException {

    public DuplicateWeeklyPlanException(Throwable cause) {
        super("A weekly plan already exists for this user and week.", cause);
    }
}
