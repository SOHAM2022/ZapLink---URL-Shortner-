package com.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a shortened URL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUrlRequest {

    /**
     * The original URL to shorten. Must be a valid HTTP/HTTPS URL.
     */
    @NotBlank(message = "URL is required")
    private String longUrl;

    /**
     * Optional custom alias. Must be alphanumeric with underscores/hyphens,
     * length between 3-20 characters.
     */
    @Size(min = 3, max = 20, message = "Custom alias must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "Custom alias can only contain letters, numbers, underscores, and hyphens")
    private String customAlias;

    /**
     * Expiry duration in minutes. If not provided, defaults to 24 hours.
     * Supported values: 1, 5, 10, 30, 60, 360, 720, 1080, 1440
     */
    @Positive(message = "Expiry minutes must be positive")
    private Integer expiryMinutes;
}
