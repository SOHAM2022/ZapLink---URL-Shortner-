package com.urlshortener.exception;

/**
 * Exception thrown when a custom alias is invalid.
 */
public class InvalidAliasException extends RuntimeException {

    public InvalidAliasException(String message) {
        super(message);
    }
}
