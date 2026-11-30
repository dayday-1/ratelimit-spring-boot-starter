package io.github.ketanbage282.ratelimit;

import io.github.ketanbage282.ratelimit.FallbackRateLimiter.FailureMode;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class FallbackRateLimiterTest {

    private static final RateLimiter BROKEN = (key, limit, window) -> {
        throw new IllegalStateException("redis down");
    };

    private static RateLimitResult call(FailureMode mode) {
        return new FallbackRateLimiter(BROKEN, new InMemoryRateLimiter(), mode)
                .tryAcquire("k", 1, Duration.ofMinutes(1));
    }

    @Test
    void failOpenAllows() {
        assertThat(call(FailureMode.FAIL_OPEN).allowed()).isTrue();
    }

    @Test
    void failClosedBlocks() {
        assertThat(call(FailureMode.FAIL_CLOSED).allowed()).isFalse();
    }

    @Test
    void fallbackToMemoryStillEnforcesLimit() {
        var limiter = new FallbackRateLimiter(BROKEN, new InMemoryRateLimiter(), FailureMode.FALLBACK_TO_MEMORY);
        assertThat(limiter.tryAcquire("k", 1, Duration.ofMinutes(1)).allowed()).isTrue();
        assertThat(limiter.tryAcquire("k", 1, Duration.ofMinutes(1)).allowed()).isFalse();
    }
}