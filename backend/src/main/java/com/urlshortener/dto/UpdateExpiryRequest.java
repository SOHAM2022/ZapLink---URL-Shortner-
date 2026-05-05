package com.urlshortener.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating URL expiry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExpiryRequest {

    /**
     * New expiry duration in minutes from current time.
     */
    @Positive(message = "Expiry minutes must be positive")
    private Integer expiryMinutes;
}
