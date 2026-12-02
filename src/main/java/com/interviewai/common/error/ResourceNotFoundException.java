package com.interviewai.common.error;

/** The requested record does not exist, or belongs to another user. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
