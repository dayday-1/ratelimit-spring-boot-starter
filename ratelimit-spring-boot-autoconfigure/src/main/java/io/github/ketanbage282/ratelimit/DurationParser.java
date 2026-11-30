package io.github.ketanbage282.ratelimit;

import java.time.Duration;

public final class DurationParser {
    private DurationParser() {}

    /** Parses "500ms", "30s", "5m", "1h", "1d". */
    public static Duration parse(String text) {
        String t = text.trim().toLowerCase();
        try {
            if (t.endsWith("ms")) return Duration.ofMillis(Long.parseLong(t.substring(0, t.length() - 2)));
            long n = Long.parseLong(t.substring(0, t.length() - 1));
            return switch (t.charAt(t.length() - 1)) {
                case 's' -> Duration.ofSeconds(n);
                case 'm' -> Duration.ofMinutes(n);
                case 'h' -> Duration.ofHours(n);
                case 'd' -> Duration.ofDays(n);
                default -> throw new IllegalArgumentException();
            };
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid window '" + text + "'. Use e.g. 30s, 1m, 1h", e);
        }
    }
}