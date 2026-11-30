package io.github.ketanbage282.ratelimit;

public interface RateLimitListener {
    void onResult(String endpoint, boolean allowed);
}