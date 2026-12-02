package com.interviewai.common.error;

/** The request conflicts with existing data, for example a duplicate email. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
