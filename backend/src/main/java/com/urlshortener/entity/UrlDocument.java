package com.urlshortener.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * MongoDB document representing a shortened URL.
 * Uses shortCode as the primary key (_id) for efficient lookups.
 * TTL index on expiry field enables automatic document deletion.
 */
@Document(collection = "urls")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrlDocument {

    /**
     * The short code serves as the unique identifier.
     * Using it as _id provides O(1) lookup performance.
     */
    @Id
    private String id;

    /**
     * The original long URL that this short URL redirects to.
     */
    private String longUrl;

    /**
     * Timestamp when this URL was created.
     */
    private Instant createdAt;

    /**
     * Expiry timestamp. MongoDB TTL index will automatically
     * delete documents after this time.
     */
    @Indexed(name = "expiry_ttl_index", expireAfter = "0s")
    private Instant expiry;

    /**
     * Number of times this short URL has been accessed.
     * Updated atomically on each redirect.
     */
    @Builder.Default
    private Long clickCount = 0L;

    /**
     * Timestamp of the last access/redirect.
     */
    private Instant lastAccessed;

    /**
     * Flag indicating if user provided a custom alias.
     */
    @Builder.Default
    private Boolean isCustomAlias = false;
}
