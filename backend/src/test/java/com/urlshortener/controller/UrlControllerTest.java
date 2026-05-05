package com.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.dto.AnalyticsResponse;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UpdateExpiryRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.exception.AliasAlreadyExistsException;
import com.urlshortener.exception.GlobalExceptionHandler;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.service.RateLimiterService;
import com.urlshortener.service.UrlShortenerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("URL Controller Tests")
class UrlControllerTest {

    @Mock
    private UrlShortenerService urlShortenerService;

    @Mock
    private RateLimiterService rateLimiterService;

    @InjectMocks
    private UrlController urlController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(urlController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Nested
    @DisplayName("POST /api/url - Create Short URL")
    class CreateShortUrlTests {

        @Test
        @DisplayName("Should create short URL successfully")
        void shouldCreateShortUrl() throws Exception {
            // Given
            CreateUrlRequest request = CreateUrlRequest.builder()
                    .longUrl("https://example.com/long/url")
                    .expiryMinutes(60)
                    .build();

            UrlResponse response = UrlResponse.builder()
                    .shortCode("abc1234")
                    .shortUrl("http://localhost:8080/abc1234")
                    .longUrl("https://example.com/long/url")
                    .createdAt(Instant.now())
                    .expiry(Instant.now().plusSeconds(3600))
                    .isCustomAlias(false)
                    .build();

            when(urlShortenerService.createShortUrl(any())).thenReturn(response);

            // When/Then
            mockMvc.perform(post("/api/url")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.shortCode").value("abc1234"))
                    .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/abc1234"))
                    .andExpect(jsonPath("$.isCustomAlias").value(false));

            verify(rateLimiterService).checkCreateRateLimit(anyString());
        }

        @Test
        @DisplayName("Should return 400 for invalid URL")
        void shouldReturn400ForInvalidUrl() throws Exception {
            // Given
            CreateUrlRequest request = CreateUrlRequest.builder()
                    .longUrl("")
                    .build();

            // When/Then
            mockMvc.perform(post("/api/url")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 409 for existing alias")
        void shouldReturn409ForExistingAlias() throws Exception {
            // Given
            CreateUrlRequest request = CreateUrlRequest.builder()
                    .longUrl("https://example.com")
                    .customAlias("existing")
                    .build();

            when(urlShortenerService.createShortUrl(any()))
                    .thenThrow(new AliasAlreadyExistsException("existing"));

            // When/Then
            mockMvc.perform(post("/api/url")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Alias already exists: existing"));
        }
    }

    @Nested
    @DisplayName("GET /{shortCode} - Redirect")
    class RedirectTests {

        @Test
        @DisplayName("Should redirect to long URL")
        void shouldRedirect() throws Exception {
            // Given
            when(urlShortenerService.resolveUrl("abc123"))
                    .thenReturn("https://example.com");

            // When/Then
            mockMvc.perform(get("/abc123"))
                    .andExpect(status().isFound())
                    .andExpect(header().string("Location", "https://example.com"));

            verify(rateLimiterService).checkRedirectRateLimit(anyString());
        }

        @Test
        @DisplayName("Should return 404 for non-existent URL")
        void shouldReturn404ForNonExistent() throws Exception {
            // Given
            when(urlShortenerService.resolveUrl("notfound"))
                    .thenThrow(new UrlNotFoundException("notfound"));

            // When/Then
            mockMvc.perform(get("/notfound"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/url/{shortCode}/analytics")
    class AnalyticsTests {

        @Test
        @DisplayName("Should return analytics")
        void shouldReturnAnalytics() throws Exception {
            // Given
            AnalyticsResponse response = AnalyticsResponse.builder()
                    .shortCode("abc123")
                    .longUrl("https://example.com")
                    .clickCount(42L)
                    .isActive(true)
                    .isCustomAlias(false)
                    .build();

            when(urlShortenerService.getAnalytics("abc123")).thenReturn(response);

            // When/Then
            mockMvc.perform(get("/api/url/abc123/analytics"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shortCode").value("abc123"))
                    .andExpect(jsonPath("$.clickCount").value(42))
                    .andExpect(jsonPath("$.isActive").value(true));
        }
    }

    @Nested
    @DisplayName("DELETE /api/url/{shortCode}")
    class DeleteTests {

        @Test
        @DisplayName("Should delete URL successfully")
        void shouldDeleteUrl() throws Exception {
            // Given
            doNothing().when(urlShortenerService).deleteUrl("abc123");

            // When/Then
            mockMvc.perform(delete("/api/url/abc123"))
                    .andExpect(status().isNoContent());

            verify(urlShortenerService).deleteUrl("abc123");
        }
    }

    @Nested
    @DisplayName("PATCH /api/url/{shortCode}/expiry")
    class UpdateExpiryTests {

        @Test
        @DisplayName("Should update expiry successfully")
        void shouldUpdateExpiry() throws Exception {
            // Given
            UpdateExpiryRequest request = UpdateExpiryRequest.builder()
                    .expiryMinutes(120)
                    .build();

            UrlResponse response = UrlResponse.builder()
                    .shortCode("abc123")
                    .shortUrl("http://localhost:8080/abc123")
                    .expiry(Instant.now().plusSeconds(7200))
                    .build();

            when(urlShortenerService.updateExpiry("abc123", 120)).thenReturn(response);

            // When/Then
            mockMvc.perform(patch("/api/url/abc123/expiry")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shortCode").value("abc123"));
        }
    }

    @Nested
    @DisplayName("Health Check")
    class HealthCheckTests {

        @Test
        @DisplayName("Should return OK")
        void shouldReturnOk() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("OK"));
        }
    }
}
