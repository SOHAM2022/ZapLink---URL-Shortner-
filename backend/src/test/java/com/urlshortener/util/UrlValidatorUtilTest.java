package com.urlshortener.util;

import com.urlshortener.exception.InvalidAliasException;
import com.urlshortener.exception.InvalidUrlException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("URL Validator Utility Tests")
class UrlValidatorUtilTest {

    private UrlValidatorUtil urlValidator;

    @BeforeEach
    void setUp() {
        urlValidator = new UrlValidatorUtil();
    }

    @Nested
    @DisplayName("URL Validation Tests")
    class UrlValidationTests {

        @ParameterizedTest
        @ValueSource(strings = {
                "https://example.com",
                "https://example.com/path",
                "https://example.com/path?query=value",
                "http://example.com",
                "https://sub.example.com",
                "https://example.com:8080/path"
        })
        @DisplayName("Should accept valid URLs")
        void shouldAcceptValidUrls(String url) {
            assertThatNoException().isThrownBy(() -> urlValidator.validateUrl(url));
        }

        @Test
        @DisplayName("Should reject empty URL")
        void shouldRejectEmptyUrl() {
            assertThatThrownBy(() -> urlValidator.validateUrl(""))
                    .isInstanceOf(InvalidUrlException.class)
                    .hasMessageContaining("cannot be empty");
        }

        @Test
        @DisplayName("Should reject null URL")
        void shouldRejectNullUrl() {
            assertThatThrownBy(() -> urlValidator.validateUrl(null))
                    .isInstanceOf(InvalidUrlException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "not-a-url",
                "ftp://example.com",
                "javascript:alert(1)",
                "file:///etc/passwd"
        })
        @DisplayName("Should reject invalid URL formats")
        void shouldRejectInvalidFormats(String url) {
            assertThatThrownBy(() -> urlValidator.validateUrl(url))
                    .isInstanceOf(InvalidUrlException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "http://localhost",
                "http://127.0.0.1",
                "http://192.168.1.1",
                "http://10.0.0.1",
                "http://172.16.0.1"
        })
        @DisplayName("Should reject private/localhost URLs")
        void shouldRejectPrivateUrls(String url) {
            assertThatThrownBy(() -> urlValidator.validateUrl(url))
                    .isInstanceOf(InvalidUrlException.class)
                    .hasMessageContaining("Private");
        }

        @Test
        @DisplayName("Should reject URL exceeding max length")
        void shouldRejectLongUrl() {
            String longUrl = "https://example.com/" + "a".repeat(2100);
            assertThatThrownBy(() -> urlValidator.validateUrl(longUrl))
                    .isInstanceOf(InvalidUrlException.class)
                    .hasMessageContaining("maximum length");
        }
    }

    @Nested
    @DisplayName("Alias Validation Tests")
    class AliasValidationTests {

        @ParameterizedTest
        @ValueSource(strings = {
                "abc",
                "my-alias",
                "my_alias",
                "MyAlias123",
                "test-url-1"
        })
        @DisplayName("Should accept valid aliases")
        void shouldAcceptValidAliases(String alias) {
            assertThatNoException().isThrownBy(() -> urlValidator.validateAlias(alias));
        }

        @Test
        @DisplayName("Should allow null alias")
        void shouldAllowNullAlias() {
            assertThatNoException().isThrownBy(() -> urlValidator.validateAlias(null));
        }

        @Test
        @DisplayName("Should reject alias too short")
        void shouldRejectShortAlias() {
            assertThatThrownBy(() -> urlValidator.validateAlias("ab"))
                    .isInstanceOf(InvalidAliasException.class)
                    .hasMessageContaining("at least 3 characters");
        }

        @Test
        @DisplayName("Should reject alias too long")
        void shouldRejectLongAlias() {
            String longAlias = "a".repeat(25);
            assertThatThrownBy(() -> urlValidator.validateAlias(longAlias))
                    .isInstanceOf(InvalidAliasException.class)
                    .hasMessageContaining("not exceed 20");
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "my alias",
                "my@alias",
                "my!alias",
                "my.alias"
        })
        @DisplayName("Should reject aliases with invalid characters")
        void shouldRejectInvalidCharacters(String alias) {
            assertThatThrownBy(() -> urlValidator.validateAlias(alias))
                    .isInstanceOf(InvalidAliasException.class)
                    .hasMessageContaining("can only contain");
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "api",
                "admin",
                "login",
                "dashboard"
        })
        @DisplayName("Should reject reserved keywords")
        void shouldRejectReservedKeywords(String alias) {
            assertThatThrownBy(() -> urlValidator.validateAlias(alias))
                    .isInstanceOf(InvalidAliasException.class)
                    .hasMessageContaining("reserved keyword");
        }
    }
}
