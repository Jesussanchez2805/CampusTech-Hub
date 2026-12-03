package com.campustech.hub.exception;

/**
 * Exception thrown when a requested domain resource does not exist (HTTP 404 Not Found).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
