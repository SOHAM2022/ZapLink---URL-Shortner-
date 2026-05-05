package com.urlshortener.exception;

/**
 * Exception thrown when a URL is not found.
 */
public class UrlNotFoundException extends RuntimeException {

    public UrlNotFoundException(String shortCode) {
        super("URL not found: " + shortCode);
    }
}
