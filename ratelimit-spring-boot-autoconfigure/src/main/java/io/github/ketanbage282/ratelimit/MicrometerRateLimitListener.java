package io.github.ketanbage282.ratelimit;

import io.micrometer.core.instrument.MeterRegistry;

public class MicrometerRateLimitListener implements RateLimitListener {

    private final MeterRegistry registry;

    public MicrometerRateLimitListener(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void onResult(String endpoint, boolean allowed) {
        registry.counter("ratelimit.requests",
                "endpoint", endpoint,
                "result", allowed ? "allowed" : "blocked").increment();
    }
}