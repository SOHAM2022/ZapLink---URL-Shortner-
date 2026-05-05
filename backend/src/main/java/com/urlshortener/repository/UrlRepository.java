package com.urlshortener.repository;

import com.urlshortener.entity.UrlDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * MongoDB repository for URL documents.
 * Provides CRUD operations and custom queries for URL management.
 */
@Repository
public interface UrlRepository extends MongoRepository<UrlDocument, String> {

    /**
     * Check if a short code already exists.
     *
     * @param id the short code to check
     * @return true if exists, false otherwise
     */
    boolean existsById(String id);

    /**
     * Find a URL document by short code that hasn't expired.
     *
     * @param id  the short code
     * @param now current timestamp
     * @return the URL document if found and not expired
     */
    @Query("{ '_id': ?0, 'expiry': { $gt: ?1 } }")
    Optional<UrlDocument> findByIdAndNotExpired(String id, Instant now);

    /**
     * Increment click count atomically and update last accessed time.
     *
     * @param id           the short code
     * @param lastAccessed the access timestamp
     */
    @Query("{ '_id': ?0 }")
    @Update("{ $inc: { 'clickCount': 1 }, $set: { 'lastAccessed': ?1 } }")
    void incrementClickCount(String id, Instant lastAccessed);
}
