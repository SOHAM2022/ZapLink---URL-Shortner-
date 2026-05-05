package com.urlshortener.exception;

/**
 * Exception thrown when a custom alias already exists.
 */
public class AliasAlreadyExistsException extends RuntimeException {

    public AliasAlreadyExistsException(String alias) {
        super("Alias already exists: " + alias);
    }
}
