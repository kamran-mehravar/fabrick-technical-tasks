package com.fabrick.exercise.task1.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component

public class NasaClient {

    private final WebClient client;
    private final String apiKey;

    @Autowired
    public NasaClient(WebClient.Builder builder,
                      @Value("${app.nasa.base-url}") String baseUrl,
                      @Value("${app.nasa.api-key}") String apiKey) {
        this.client = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        System.out.println("NASA baseUrl = " + baseUrl);
    }

    public Mono<JsonNode> lookupNeoById(String asteroidId) {
        return client.get()
                .uri(uri -> uri.path("/neo/{id}")
                        .queryParam("api_key", apiKey)
                        .build(asteroidId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }
}
