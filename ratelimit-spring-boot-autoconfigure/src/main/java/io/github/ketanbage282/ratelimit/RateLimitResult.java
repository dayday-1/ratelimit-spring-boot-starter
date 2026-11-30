package io.github.ketanbage282.ratelimit;

public record RateLimitResult(boolean allowed, long remaining, long retryAfterSeconds) {}