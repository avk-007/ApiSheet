package com.example.serviceexercises.common;

/**
 * Business exception for rule violations.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
