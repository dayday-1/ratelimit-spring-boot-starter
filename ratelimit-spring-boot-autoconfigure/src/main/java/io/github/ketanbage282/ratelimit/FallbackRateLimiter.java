package io.github.ketanbage282.ratelimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class FallbackRateLimiter implements RateLimiter {

    public enum FailureMode { FAIL_OPEN, FAIL_CLOSED, FALLBACK_TO_MEMORY }

    private static final Logger log = LoggerFactory.getLogger(FallbackRateLimiter.class);

    private final RateLimiter primary;
    private final RateLimiter fallback;
    private final FailureMode mode;

    public FallbackRateLimiter(RateLimiter primary, RateLimiter fallback, FailureMode mode) {
        this.primary = primary;
        this.fallback = fallback;
        this.mode = mode;
    }

    @Override
    public RateLimitResult tryAcquire(String key, int limit, Duration window) {
        try {
            return primary.tryAcquire(key, limit, window);
        } catch (RuntimeException e) {
            log.warn("Rate limiter backend failed ({}), applying {}", e.toString(), mode);
            return switch (mode) {
                case FAIL_OPEN -> new RateLimitResult(true, limit, 0);
                case FAIL_CLOSED -> new RateLimitResult(false, 0, 1);
                case FALLBACK_TO_MEMORY -> fallback.tryAcquire(key, limit, window);
            };
        }
    }
}