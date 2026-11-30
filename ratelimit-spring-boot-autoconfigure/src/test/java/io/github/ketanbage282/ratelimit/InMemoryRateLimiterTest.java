package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryRateLimiterTest {

    static class MutableClock extends Clock {
        private long millis = 0;
        void advance(Duration d) { millis += d.toMillis(); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return Instant.ofEpochMilli(millis); }
        @Override public long millis() { return millis; }
    }

    @Test
    void allowsUpToLimitThenBlocks() {
        var limiter = new InMemoryRateLimiter(new MutableClock());
        for (int i = 0; i < 3; i++) {
            assertThat(limiter.tryAcquire("u1", 3, Duration.ofMinutes(1)).allowed()).isTrue();
        }
        var blocked = limiter.tryAcquire("u1", 3, Duration.ofMinutes(1));
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.retryAfterSeconds()).isGreaterThan(0);
    }

    @Test
    void keysAreIndependent() {
        var limiter = new InMemoryRateLimiter(new MutableClock());
        limiter.tryAcquire("a", 1, Duration.ofMinutes(1));
        assertThat(limiter.tryAcquire("a", 1, Duration.ofMinutes(1)).allowed()).isFalse();
        assertThat(limiter.tryAcquire("b", 1, Duration.ofMinutes(1)).allowed()).isTrue();
    }

    @Test
    void windowResetsAfterExpiry() {
        var clock = new MutableClock();
        var limiter = new InMemoryRateLimiter(clock);
        limiter.tryAcquire("u", 1, Duration.ofSeconds(10));
        assertThat(limiter.tryAcquire("u", 1, Duration.ofSeconds(10)).allowed()).isFalse();
        clock.advance(Duration.ofSeconds(11));
        assertThat(limiter.tryAcquire("u", 1, Duration.ofSeconds(10)).allowed()).isTrue();
    }

    @Test
    void isThreadSafe() throws Exception {
        var limiter = new InMemoryRateLimiter(new MutableClock());
        var allowed = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(16);
        var tasks = new java.util.ArrayList<Callable<Void>>();
        for (int i = 0; i < 1000; i++) {
            tasks.add(() -> {
                if (limiter.tryAcquire("shared", 100, Duration.ofMinutes(1)).allowed()) {
                    allowed.incrementAndGet();
                }
                return null;
            });
        }
        pool.invokeAll(tasks);
        pool.shutdown();
        assertThat(allowed.get()).isEqualTo(100);
    }
}