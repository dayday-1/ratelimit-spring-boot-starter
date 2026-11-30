package io.github.ketanbage282.ratelimit;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration(afterName = "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration")
@ConditionalOnProperty(prefix = "ratelimit", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(RateLimitProperties.class)
public class RateLimitAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(StringRedisTemplate.class)
    @ConditionalOnBean(StringRedisTemplate.class)
    @ConditionalOnProperty(prefix = "ratelimit", name = "backend", havingValue = "redis", matchIfMissing = true)
    static class RedisBackendConfiguration {
        @Bean
        @ConditionalOnMissingBean(RateLimiter.class)
        RateLimiter redisRateLimiter(StringRedisTemplate template, RateLimitProperties props) {
            return new FallbackRateLimiter(
                    new RedisRateLimiter(template, props.getKeyPrefix()),
                    new InMemoryRateLimiter(),
                    props.getOnFailure());
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = "org.springframework.web.bind.annotation.RestControllerAdvice")
    static class WebConfiguration {
        @Bean
        @ConditionalOnMissingBean
        RateLimitExceptionHandler rateLimitExceptionHandler() {
            return new RateLimitExceptionHandler();
        }
    }

    @Bean
    @ConditionalOnMissingBean(RateLimiter.class)
    RateLimiter inMemoryRateLimiter() {
        return new InMemoryRateLimiter();
    }

    @Bean
    @ConditionalOnMissingBean
    KeyResolver rateLimitKeyResolver() {
        return new KeyResolver();
    }

    @Bean
    @ConditionalOnMissingBean
    RateLimitAspect rateLimitAspect(RateLimiter limiter, KeyResolver keyResolver) {
        return new RateLimitAspect(limiter, keyResolver);
    }
}