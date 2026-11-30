package io.github.ketanbage282.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRateLimiter implements RateLimiter {

    private record Window(long startMillis, int count) {}

    private final Clock clock;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public InMemoryRateLimiter() {
        this(Clock.systemUTC());
    }

    public InMemoryRateLimiter(Clock clock) {
        this.clock = clock;
    }

    @Override
    public RateLimitResult tryAcquire(String key, int limit, Duration window) {
        long now = clock.millis();
        long windowMs = window.toMillis();

        // compute() is atomic per key, so concurrent calls are safe
        Window w = windows.compute(key, (k, cur) -> {
            if (cur == null || now - cur.startMillis() >= windowMs) {
                return new Window(now, 1);
            }
            return new Window(cur.startMillis(), cur.count() + 1);
        });

        boolean allowed = w.count() <= limit;
        long remaining = Math.max(0, limit - w.count());
        long retryAfter = allowed ? 0
                : Math.max(1, (w.startMillis() + windowMs - now + 999) / 1000);
        return new RateLimitResult(allowed, remaining, retryAfter);
    }
}