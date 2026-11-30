package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitListenerTest {

    public static class Service {
        @RateLimit(key = "#id", limit = 1, window = "1m")
        public String call(String id) { return "ok"; }
    }

    @Test
    void reportsAllowedAndBlocked() {
        List<String> events = new ArrayList<>();
        RateLimitListener listener = (endpoint, allowed) ->
                events.add(endpoint + ":" + (allowed ? "allowed" : "blocked"));

        var factory = new AspectJProxyFactory(new Service());
        factory.addAspect(new RateLimitAspect(new InMemoryRateLimiter(), new KeyResolver(), listener));
        Service s = factory.getProxy();

        s.call("a");
        try { s.call("a"); } catch (RateLimitExceededException ignored) {}

        assertThat(events).containsExactly("Service.call:allowed", "Service.call:blocked");
    }
}