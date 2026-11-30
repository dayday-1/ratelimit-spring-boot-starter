package io.github.ketanbage282.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.time.Duration;
import java.util.List;

public class RedisRateLimiter implements RateLimiter {

    // INCR + set expiry on first hit + return count and remaining TTL, atomically
    private static final String LUA = """
            local c = redis.call('INCR', KEYS[1])
            local ttl = redis.call('PTTL', KEYS[1])
            if c == 1 or ttl < 0 then
              redis.call('PEXPIRE', KEYS[1], ARGV[1])
              ttl = tonumber(ARGV[1])
            end
            return {c, ttl}
            """;

    @SuppressWarnings("rawtypes")
    private static final DefaultRedisScript<List> SCRIPT = new DefaultRedisScript<>(LUA, List.class);

    private final StringRedisTemplate redis;
    private final String prefix;

    public RedisRateLimiter(StringRedisTemplate redis, String prefix) {
        this.redis = redis;
        this.prefix = prefix;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RateLimitResult tryAcquire(String key, int limit, Duration window) {
        List<Long> res = (List<Long>) redis.execute(
                SCRIPT, List.of(prefix + key), String.valueOf(window.toMillis()));
        long count = res.get(0);
        long ttlMs = res.get(1);

        boolean allowed = count <= limit;
        long remaining = Math.max(0, limit - count);
        long retryAfter = allowed ? 0 : Math.max(1, (ttlMs + 999) / 1000);
        return new RateLimitResult(allowed, remaining, retryAfter);
    }
}