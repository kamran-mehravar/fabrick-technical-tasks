package com.fabrick.exercise.task2.client;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AwcClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.awc.base-url}")
    String baseUrl;

    private WebClient client() {
        return webClientBuilder.build();
    }

    public Mono<JsonNode> getAirportById(String icao) {
        String url = baseUrl + "/api/data/airport?ids=" + icao + "&format=json";
        return client().get().uri(url).accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(JsonNode.class);
    }

    public Mono<JsonNode> getStationById(String id) {
        String url = baseUrl + "/api/data/stationinfo?ids=" + id + "&format=json";
        return client().get().uri(url).accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(JsonNode.class);
    }

    public Mono<JsonNode> getAirportsByBbox(double minLat, double minLon, double maxLat, double maxLon) {
        String url = baseUrl + "/api/data/airport?bbox=" + minLat + "," + minLon + "," + maxLat + "," + maxLon + "&format=json";
        return client().get().uri(url).accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(JsonNode.class);
    }

    public Mono<JsonNode> getStationsByBbox(double minLat, double minLon, double maxLat, double maxLon) {
        String url = baseUrl + "/api/data/stationinfo?bbox=" + minLat + "," + minLon + "," + maxLat + "," + maxLon + "&format=json";
        return client().get().uri(url).accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(JsonNode.class);
    }
}
