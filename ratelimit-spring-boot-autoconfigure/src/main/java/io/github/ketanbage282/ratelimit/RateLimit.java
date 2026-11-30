package io.github.ketanbage282.ratelimit;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    /** SpEL expression for the limit key, e.g. "#userId". Empty = method name. */
    String key() default "";
    /** Max requests allowed per window. */
    int limit() default 100;
    /** Window like "30s", "1m", "1h". */
    String window() default "1m";
}