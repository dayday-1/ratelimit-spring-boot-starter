package io.github.ketanbage282.demo_app;

import io.github.ketanbage282.ratelimit.RateLimit;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @RateLimit(key = "#userId", limit = 3, window = "30s")
    @GetMapping("/hello")
    public String hello(@RequestParam String userId) {
        return "Hello " + userId;
    }
}