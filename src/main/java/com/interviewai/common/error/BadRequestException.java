package com.interviewai.common.error;

/** The request is well formed but cannot be processed (bad input or wrong state). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
