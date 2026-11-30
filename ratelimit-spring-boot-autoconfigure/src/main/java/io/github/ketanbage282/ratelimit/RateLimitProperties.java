package io.github.ketanbage282.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ratelimit")
public class RateLimitProperties {

    public enum Backend { REDIS, MEMORY }

    private boolean enabled = true;
    private String keyPrefix = "rl:";
    private Backend backend = Backend.REDIS;
    private FallbackRateLimiter.FailureMode onFailure = FallbackRateLimiter.FailureMode.FAIL_OPEN;

    public FallbackRateLimiter.FailureMode getOnFailure() { return onFailure; }
    public void setOnFailure(FallbackRateLimiter.FailureMode onFailure) { this.onFailure = onFailure; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getKeyPrefix() { return keyPrefix; }
    public void setKeyPrefix(String keyPrefix) { this.keyPrefix = keyPrefix; }
    public Backend getBackend() { return backend; }
    public void setBackend(Backend backend) { this.backend = backend; }
}