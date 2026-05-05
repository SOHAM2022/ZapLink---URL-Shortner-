package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response DTO for URL operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrlResponse {

    /**
     * The generated or custom short code.
     */
    private String shortCode;

    /**
     * The complete short URL ready for sharing.
     */
    private String shortUrl;

    /**
     * The original long URL.
     */
    private String longUrl;

    /**
     * When the URL was created.
     */
    private Instant createdAt;

    /**
     * When the URL will expire.
     */
    private Instant expiry;

    /**
     * Whether user provided a custom alias.
     */
    private Boolean isCustomAlias;
}
