package com.chatbot.api.service;

import com.chatbot.api.config.RateLimitConfig;
import com.chatbot.api.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final RateLimitConfig config;

    public RateLimitService(RateLimitConfig config) {
        this.config = config;
    }

    /**
     * Consumes one token for the given key. Throws RateLimitExceededException if limit exceeded.
     *
     * @param key client identifier (e.g. IP or user id)
     */
    public void consumeOrThrow(String key) {
        Bucket bucket = resolveBucket(key);
        if (!bucket.tryConsume(1)) {
            throw new RateLimitExceededException(config.getRequestsPerMinute());
        }
    }

    private Bucket resolveBucket(String key) {
        return buckets.computeIfAbsent(key, k -> createBucket());
    }

    private Bucket createBucket() {
        Bandwidth limit = Bandwidth.classic(
                config.getRequestsPerMinute(),
                Refill.greedy(config.getRequestsPerMinute(), Duration.ofMinutes(1))
        );
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
