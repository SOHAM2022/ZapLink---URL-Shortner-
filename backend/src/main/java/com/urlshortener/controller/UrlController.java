package com.urlshortener.controller;

import com.urlshortener.dto.AnalyticsResponse;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UpdateExpiryRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.RateLimiterService;
import com.urlshortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * REST controller for URL shortening operations.
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class UrlController {

    private final UrlShortenerService urlShortenerService;
    private final RateLimiterService rateLimiterService;

    /**
     * Create a new shortened URL.
     *
     * @param request     the creation request
     * @param httpRequest the HTTP request (for rate limiting)
     * @return the created URL response
     */
    @PostMapping("/api/url")
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            HttpServletRequest httpRequest) {

        String clientIp = getClientIp(httpRequest);
        rateLimiterService.checkCreateRateLimit(clientIp);

        log.info("Creating short URL for: {} from IP: {}", request.getLongUrl(), clientIp);

        UrlResponse response = urlShortenerService.createShortUrl(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Redirect to the original URL.
     *
     * @param shortCode   the short code
     * @param httpRequest the HTTP request (for rate limiting)
     * @return redirect response
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest httpRequest) {

        String clientIp = getClientIp(httpRequest);
        rateLimiterService.checkRedirectRateLimit(clientIp);

        log.debug("Redirect request for: {} from IP: {}", shortCode, clientIp);

        String longUrl = urlShortenerService.resolveUrl(shortCode);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }

    /**
     * Get analytics for a short URL.
     *
     * @param shortCode the short code
     * @return analytics response
     */
    @GetMapping("/api/url/{shortCode}/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics(@PathVariable String shortCode) {
        log.debug("Analytics request for: {}", shortCode);

        AnalyticsResponse response = urlShortenerService.getAnalytics(shortCode);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete a short URL.
     *
     * @param shortCode the short code
     * @return no content response
     */
    @DeleteMapping("/api/url/{shortCode}")
    public ResponseEntity<Void> deleteUrl(@PathVariable String shortCode) {
        log.info("Delete request for: {}", shortCode);

        urlShortenerService.deleteUrl(shortCode);

        return ResponseEntity.noContent().build();
    }

    /**
     * Update expiry for a short URL.
     *
     * @param shortCode the short code
     * @param request   the update request
     * @return updated URL response
     */
    @PatchMapping("/api/url/{shortCode}/expiry")
    public ResponseEntity<UrlResponse> updateExpiry(
            @PathVariable String shortCode,
            @Valid @RequestBody UpdateExpiryRequest request) {

        log.info("Update expiry request for: {} to {} minutes", shortCode, request.getExpiryMinutes());

        UrlResponse response = urlShortenerService.updateExpiry(shortCode, request.getExpiryMinutes());

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/api/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    /**
     * Extract client IP address from request.
     * Handles proxied requests with X-Forwarded-For header.
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            // Take the first IP in case of multiple proxies
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp.trim();
        }

        return request.getRemoteAddr();
    }
}
