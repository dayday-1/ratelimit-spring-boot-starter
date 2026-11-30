package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
class RedisRateLimiterTest {

    @Container
    static GenericContainer<?> redis =
            new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    static RedisRateLimiter limiter;

    @BeforeAll
    static void setUp() {
        var cf = new LettuceConnectionFactory(redis.getHost(), redis.getMappedPort(6379));
        cf.afterPropertiesSet();
        limiter = new RedisRateLimiter(new StringRedisTemplate(cf), "rl:");
    }

    @Test
    void allowsUpToLimitThenBlocks() {
        String key = UUID.randomUUID().toString();
        for (int i = 0; i < 3; i++) {
            assertThat(limiter.tryAcquire(key, 3, Duration.ofMinutes(1)).allowed()).isTrue();
        }
        var blocked = limiter.tryAcquire(key, 3, Duration.ofMinutes(1));
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.retryAfterSeconds()).isBetween(1L, 60L);
    }

    @Test
    void windowExpires() throws Exception {
        String key = UUID.randomUUID().toString();
        limiter.tryAcquire(key, 1, Duration.ofSeconds(1));
        assertThat(limiter.tryAcquire(key, 1, Duration.ofSeconds(1)).allowed()).isFalse();
        Thread.sleep(1200);
        assertThat(limiter.tryAcquire(key, 1, Duration.ofSeconds(1)).allowed()).isTrue();
    }

    @Test
    void isAtomicUnderConcurrency() throws Exception {
        String key = UUID.randomUUID().toString();
        var allowed = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(16);
        var tasks = new java.util.ArrayList<Callable<Void>>();
        for (int i = 0; i < 500; i++) {
            tasks.add(() -> {
                if (limiter.tryAcquire(key, 100, Duration.ofMinutes(1)).allowed()) {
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