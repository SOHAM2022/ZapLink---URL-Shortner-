package com.urlshortener.util;

import com.urlshortener.exception.InvalidAliasException;
import com.urlshortener.exception.InvalidUrlException;
import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Utility class for URL and alias validation.
 */
@Component
public class UrlValidatorUtil {

    private static final UrlValidator URL_VALIDATOR = new UrlValidator(new String[] { "http", "https" },
            UrlValidator.ALLOW_LOCAL_URLS);

    private static final Pattern ALIAS_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{3,20}$");

    private static final int MAX_URL_LENGTH = 2048;

    // Reserved keywords that cannot be used as aliases
    private static final Set<String> RESERVED_KEYWORDS = Set.of(
            "api", "admin", "login", "logout", "register", "signup",
            "dashboard", "analytics", "settings", "profile", "help",
            "about", "contact", "terms", "privacy", "status", "health");

    // Private IP ranges to block
    private static final Pattern PRIVATE_IP_PATTERN = Pattern.compile(
            "^(10\\.|172\\.(1[6-9]|2[0-9]|3[01])\\.|192\\.168\\.|127\\.|0\\.0\\.0\\.0|localhost)");

    /**
     * Validate a URL format and security constraints.
     *
     * @param url the URL to validate
     * @throws InvalidUrlException if URL is invalid
     */
    public void validateUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new InvalidUrlException("URL cannot be empty");
        }

        if (url.length() > MAX_URL_LENGTH) {
            throw new InvalidUrlException("URL exceeds maximum length of " + MAX_URL_LENGTH + " characters");
        }

        // Check for invisible/control characters
        if (containsControlCharacters(url)) {
            throw new InvalidUrlException("URL contains invalid control characters");
        }

        if (!URL_VALIDATOR.isValid(url)) {
            throw new InvalidUrlException("Invalid URL format. Must be a valid HTTP or HTTPS URL");
        }

        // Block private/localhost URLs in production
        if (isPrivateUrl(url)) {
            throw new InvalidUrlException("Private/localhost URLs are not allowed");
        }
    }

    /**
     * Validate a custom alias.
     *
     * @param alias the alias to validate
     * @throws InvalidAliasException if alias is invalid
     */
    public void validateAlias(String alias) {
        if (alias == null || alias.isBlank()) {
            return; // Null alias is allowed (auto-generate)
        }

        if (alias.length() < 3) {
            throw new InvalidAliasException("Alias must be at least 3 characters long");
        }

        if (alias.length() > 20) {
            throw new InvalidAliasException("Alias must not exceed 20 characters");
        }

        if (!ALIAS_PATTERN.matcher(alias).matches()) {
            throw new InvalidAliasException(
                    "Alias can only contain letters, numbers, underscores, and hyphens");
        }

        if (RESERVED_KEYWORDS.contains(alias.toLowerCase())) {
            throw new InvalidAliasException("'" + alias + "' is a reserved keyword and cannot be used as an alias");
        }
    }

    /**
     * Check if URL contains control characters.
     */
    private boolean containsControlCharacters(String url) {
        for (char c : url.toCharArray()) {
            if (Character.isISOControl(c) && c != '\t' && c != '\n' && c != '\r') {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if URL points to a private/localhost address.
     */
    private boolean isPrivateUrl(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            // Check for localhost variations
            if (host.equalsIgnoreCase("localhost") ||
                    host.equals("127.0.0.1") ||
                    host.equals("0.0.0.0")) {
                return true;
            }

            // Check private IP patterns
            if (PRIVATE_IP_PATTERN.matcher(host).find()) {
                return true;
            }

            // Additional check for resolved IP
            try {
                InetAddress address = InetAddress.getByName(host);
                return address.isLoopbackAddress() ||
                        address.isSiteLocalAddress() ||
                        address.isLinkLocalAddress();
            } catch (Exception e) {
                // If we can't resolve, allow it (might be a valid external domain)
                return false;
            }
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
