package com.urlshortener.exception;

/**
 * Exception thrown when a URL format is invalid.
 */
public class InvalidUrlException extends RuntimeException {

    public InvalidUrlException(String message) {
        super(message);
    }
}
