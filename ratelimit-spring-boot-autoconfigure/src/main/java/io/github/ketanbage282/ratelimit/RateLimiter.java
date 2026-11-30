package io.github.ketanbage282.ratelimit;

import java.time.Duration;

public interface RateLimiter {
    RateLimitResult tryAcquire(String key, int limit, Duration window);
}