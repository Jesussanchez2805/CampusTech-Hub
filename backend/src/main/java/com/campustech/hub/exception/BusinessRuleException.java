package com.campustech.hub.exception;

/**
 * Exception thrown when a domain or business rule is violated (HTTP 409 Conflict).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
