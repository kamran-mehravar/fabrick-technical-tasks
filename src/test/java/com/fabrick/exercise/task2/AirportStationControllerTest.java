package com.fabrick.exercise.task2;

import lombok.extern.slf4j.Slf4j;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.io.IOException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("task2")
@Slf4j
class AirportStationControllerTest {

    static MockWebServer server;

    @Autowired
    WebTestClient webTestClient;

    @BeforeAll
    static void setup() throws IOException {
        log.info("=== [TEST] Starting MockWebServer ===");
        server = new MockWebServer();
        server.start();
        log.info("=== [TEST] MockWebServer started at: {} ===", server.url("/"));
    }

    @AfterAll
    static void tearDown() throws IOException {
        log.info("=== [TEST] Shutting down MockWebServer ===");
        server.shutdown();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("app.awc.base-url", () -> server.url("/").toString());
    }

    @Test
    void shouldReturnAirportsNearStationSortedByDistance() {

        log.info("\n\n========== [TEST START] shouldReturnAirportsNearStationSortedByDistance ==========\n");

        // ---- stage 1: Mock  stationinfo ----
        String stationBody = """
        [
          {
            "id": "KJFK",
            "site": "NEW YORK/JOHN F KENNEDY INTL",
            "state": "NY",
            "country": "US",
            "lat": 40.6399,
            "lon": -73.7787,
            "elev": 4.0
          }
        ]
        """;

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(stationBody));

        log.info("[TEST] Enqueued mock response for stationinfo?id=KJFK");

        // ---- stage2: Mock answer bbox/airport ----
        String airportsBody = """
        [
          {
            "icaoId": "KJFK",
            "name": "NEW YORK/JOHN F KENNEDY INTL",
            "state": "NY",
            "country": "US",
            "lat": 40.6399,
            "lon": -73.7787,
            "elev": 4.0
          },
          {
            "icaoId": "KLGA",
            "name": "NEW YORK LA GUARDIA",
            "state": "NY",
            "country": "US",
            "lat": 40.7772,
            "lon": -73.8726,
            "elev": 3.0
          }
        ]
        """;

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(airportsBody));

        log.info("[TEST] Enqueued mock response for /airport?bbox=...");

        // ---- endpoint ----
        log.info("[TEST] Calling endpoint: /api/fabrick/v1.0/stations/KJFK/airports?closestBy=1.0");

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/fabrick/v1.0/stations/{stationId}/airports")
                        .queryParam("closestBy", "1.0")
                        .build("KJFK"))
                .exchange()

                // ==== ASSERT =====
                .expectStatus().isOk()

                // ==== ASSERT ====
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)

                // first: KJFK
                .jsonPath("$[0].id").isEqualTo("KJFK")
                .jsonPath("$[0].distanceKm").isEqualTo(0.0)

                // second: KLGA
                .jsonPath("$[1].id").isEqualTo("KLGA");

        log.info("\n========== [TEST PASSED] shouldReturnAirportsNearStationSortedByDistance ==========\n");
    }
}
