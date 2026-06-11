package com.desofs.project.infrastructure.ratelimit;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RedisRateLimitConfigurationTest {

    @Test
    void bucket4jJedisPool_WhenRedisUnavailable_FailsFast() {
        RateLimitRedisProperties properties = new RateLimitRedisProperties();
        properties.setHost("127.0.0.1");
        properties.setPort(1);
        properties.setUsername("user");
        properties.setPassword("password");
        properties.setDatabase(0);
        properties.setConnectTimeout(Duration.ofMillis(10));
        properties.setTimeout(Duration.ofMillis(10));

        assertThatThrownBy(() -> new RedisRateLimitConfiguration().bucket4jJedisPool(properties))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unable to connect");
    }
}
