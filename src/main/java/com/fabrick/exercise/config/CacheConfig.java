package com.fabrick.exercise.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.time.Duration;
/* 
@Configuration
public class CacheConfig {

    @Bean
    public Cache<String, Mono<JsonNode>> asteroidCacheMono() {
    return Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofHours(12))
            .build();
}
}
*/
//with value from application.yml


@Configuration
public class CacheConfig {

    @Value("${app.cache.ttl-hours:12}")
    private int ttlHours;

    @Bean
    public Cache<String, Mono<JsonNode>> generalCache() {
        System.out.println("========== Cache TTL set to ==========> " + ttlHours + " hours");
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(Duration.ofHours(ttlHours))
                .build();
    }
}
