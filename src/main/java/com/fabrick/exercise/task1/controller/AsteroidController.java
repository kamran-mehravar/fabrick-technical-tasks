package com.fabrick.exercise.task1.controller;

import com.fabrick.exercise.task1.model.AsteroidPath;
import com.fabrick.exercise.task1.service.AsteroidService;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Profile;





@RestController
@RequestMapping("/api/fabrick/v1.0/asteroids")
@RequiredArgsConstructor
public class AsteroidController {

    private final AsteroidService asteroidService;

    @GetMapping("/{asteroidId}/paths")
    public Flux<AsteroidPath> getAsteroidPaths(
            @PathVariable String asteroidId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {
        return asteroidService.getPaths(asteroidId, fromDate, toDate);
    }

    @GetMapping("/health")
    public Map<String, Object> health(
        @Value("${app.cache.ttl-hours:12}") int ttlHours,
        @Value("${spring.profiles.active:default}") String profile
    )   {
    Map<String, Object> status = new LinkedHashMap<>();

    status.put("status", "UP");
    status.put("cache", "enabled");
    status.put("cache_ttl_hours", ttlHours);
    status.put("profile", profile);
    status.put("timestamp", java.time.ZonedDateTime.now().toString());
    status.put("version", "1.0");

    return status;
    }

}
