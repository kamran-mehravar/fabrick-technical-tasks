package com.fabrick.exercise.task2.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fabrick.exercise.task2.client.AwcClient;
import com.fabrick.exercise.task2.model.AirportDto;
import com.fabrick.exercise.task2.model.GeoPoint;
import com.fabrick.exercise.task2.model.StationDto;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service

@RequiredArgsConstructor
@Slf4j
public class AirportStationService {

    private final AwcClient awc;
    private final Cache<String, Mono<JsonNode>> generalCache;

    // -------------------- Helpers --------------------
    // Haversine formula to calculate distance between two geo points
    private static double distanceKm(GeoPoint a, GeoPoint b) {
        double R = 6371.0088;
        double dLat = Math.toRadians(b.lat() - a.lat());
        double dLon = Math.toRadians(b.lon() - a.lon());
        double la1 = Math.toRadians(a.lat());
        double la2 = Math.toRadians(b.lat());
        double h = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(la1) * Math.cos(la2) * Math.sin(dLon/2) * Math.sin(dLon/2);
        return 2 * R * Math.asin(Math.sqrt(h));
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    
    private static double[] bboxAround(GeoPoint c, double d) {
        double minLat = clamp(c.lat() - d, -90, 90);
        double maxLat = clamp(c.lat() + d, -90, 90);
        double minLon = clamp(c.lon() - d, -180, 180);
        double maxLon = clamp(c.lon() + d, -180, 180);
        return new double[]{minLat, minLon, maxLat, maxLon};
    }

    // -------------------- Cache wrappers --------------------
    private Mono<JsonNode> cached(String key, Mono<JsonNode> supplier) {
    log.info("---- [Checking Cache] key={}", key);

    return generalCache.get(key, k -> {
        log.info("---- [CACHE MISS] -> Calling remote API for key={}", key);
        return supplier
                .doOnSubscribe(sub -> log.info("---- [API CALL STARTED] key={}", key))
                .doOnSuccess(res -> log.info("---- [API CALL DONE] key={} size={}", key, (res != null ? res.size() : -1)))
                .cache();
    })
    .doOnSubscribe(sub -> log.info("---- [Cache Lookup] key={}", key))
    .doOnSuccess(res -> {
        log.info("---- [Cache HIT] key={} -> Returning cached Mono", key);
    });
  }

    private Mono<JsonNode> airportByIdCached(String icao) {
    return cached("t2:airport:id:" + icao, awc.getAirportById(icao));
  }

  private Mono<JsonNode> stationByIdCached(String id) {
      return cached("t2:station:id:" + id, awc.getStationById(id));
  }

  private Mono<JsonNode> airportsByBboxCached(double lonMin, double latMin, double lonMax, double latMax) {
    String key = "t2:airport:bbox:" + lonMin + "," + latMin + "," + lonMax + "," + latMax;

    // AwcClient: (minLat, minLon, maxLat, maxLon)
    return cached(key, awc.getAirportsByBbox(
            latMin,  // minLat
            lonMin,  // minLon
            latMax,  // maxLat
            lonMax   // maxLon
    ));
}

  private Mono<JsonNode> stationsByBboxCached(double lonMin, double latMin, double lonMax, double latMax) {
    String key = "t2:station:bbox:" + lonMin + "," + latMin + "," + lonMax + "," + latMax;

    return cached(key, awc.getStationsByBbox(
            latMin,  // minLat
            lonMin,  // minLon
            latMax,  // maxLat
            lonMax   // maxLon
    ));
  }

    // -------------------- Parsers --------------------
    // if GeoJSON format:
    private static Flux<AirportDto> parseAirportsFromGeoJson(JsonNode root) {
        JsonNode features = root.path("features");
        if (!features.isArray()) return Flux.empty();

        return Flux.fromIterable(features).map(f -> {
            JsonNode props = f.path("properties");
            JsonNode coords = f.path("geometry").path("coordinates"); // [lon, lat]

            // Some APIs use different fields like icaoId/id
            String id = props.hasNonNull("icaoId") ? props.path("icaoId").asText(null)
                    : props.path("id").asText(null);

            double lon = coords.has(0) ? coords.get(0).asDouble() : props.path("lon").asDouble();
            double lat = coords.has(1) ? coords.get(1).asDouble() : props.path("lat").asDouble();

            return AirportDto.builder()
                    .id(id)
                    .name(props.path("name").asText(null))
                    .state(props.path("state").asText(null))
                    .country(props.path("country").asText(null))
                    .latitude(lat)
                    .longitude(lon)
                    .elevation(props.path("elev").asDouble(props.path("elevation").asDouble()))
                    .build();
        });
    }

    private static Flux<StationDto> parseStationsFromGeoJson(JsonNode root) {
        JsonNode features = root.path("features");
        if (!features.isArray()) return Flux.empty();

        return Flux.fromIterable(features).map(f -> {
            JsonNode props = f.path("properties");
            JsonNode coords = f.path("geometry").path("coordinates"); // [lon, lat]

            double lon = coords.has(0) ? coords.get(0).asDouble() : props.path("lon").asDouble();
            double lat = coords.has(1) ? coords.get(1).asDouble() : props.path("lat").asDouble();

            return StationDto.builder()
                    .id(props.path("id").asText(null))
                    .site(props.path("site").asText(null))
                    .state(props.path("state").asText(null))
                    .country(props.path("country").asText(null))
                    .latitude(lat)
                    .longitude(lon)
                    .elevation(props.path("elev").asDouble(props.path("elevation").asDouble()))
                    .build();
        });
    }

      // -------------------- Mappers from simple array format --------------------
    private static AirportDto mapAirportFromArray(JsonNode a) {
        return AirportDto.builder()
                .id(a.path("icaoId").asText(a.path("id").asText(null)))
                .name(a.path("name").asText(null))
                .state(a.path("state").asText(null))
                .country(a.path("country").asText(null))
                .latitude(a.path("lat").asDouble())
                .longitude(a.path("lon").asDouble())
                .elevation(a.path("elev").asDouble(a.path("elevation").asDouble()))
                .build();
    }

    private static StationDto mapStationFromArray(JsonNode s) {
        return StationDto.builder()
                .id(s.path("id").asText(null))
                .site(s.path("site").asText(null))
                .state(s.path("state").asText(null))
                .country(s.path("country").asText(null))
                .latitude(s.path("lat").asDouble())
                .longitude(s.path("lon").asDouble())
                .elevation(s.path("elev").asDouble(s.path("elevation").asDouble()))
                .build();
    }

    // -------------------- Public APIs --------------------
    public Flux<StationDto> stationsNearAirport(String icao, double closestBy) {
        return airportByIdCached(icao)
                .flatMapMany(root -> {
                    if (root == null || root.isNull() || root.isMissingNode()) {
                        return Flux.error(new IllegalArgumentException("Airport not found: " + icao));
                    }

                    GeoPoint center;

                    if (root.has("features")) {
                        // GeoJSON
                        JsonNode features = root.path("features");
                        if (!features.isArray() || features.size() == 0) {
                            return Flux.error(new IllegalArgumentException("Airport not found: " + icao));
                        }
                        JsonNode coords = features.get(0).path("geometry").path("coordinates"); // [lon, lat]
                        double lon = coords.get(0).asDouble();
                        double lat = coords.get(1).asDouble();
                        center = new GeoPoint(lat, lon);
                    } else if (root.isArray() && root.size() > 0) {
                        // Simple array
                        AirportDto ap = mapAirportFromArray(root.get(0));
                        center = new GeoPoint(ap.getLatitude(), ap.getLongitude());
                    } else {
                        return Flux.error(new IllegalArgumentException("Airport not found: " + icao));
                    }

                    double[] bb = bboxAround(center, closestBy);
                    double lonMin = bb[1], latMin = bb[0], lonMax = bb[3], latMax = bb[2];
                    log.info("stationsNearAirport({}) bbox(lonMin,latMin,lonMax,latMax) = {},{},{},{}",
                            icao, lonMin, latMin, lonMax, latMax);

                    return stationsByBboxCached(lonMin, latMin, lonMax, latMax)
                            .flatMapMany(bboxRoot -> {
                                if (bboxRoot.has("features")) {
                                    JsonNode features = bboxRoot.path("features");
                                    log.info("stations features count = {}", features.isArray() ? features.size() : -1);
                                    return parseStationsFromGeoJson(bboxRoot);
                                } else if (bboxRoot.isArray()) {
                                    log.info("stations array count = {}", bboxRoot.size());
                                    return Flux.fromIterable(bboxRoot).map(AirportStationService::mapStationFromArray);
                                } else {
                                    return Flux.empty();
                                }
                            })
                            .map(s -> {
                                s.setDistanceKm(distanceKm(center, new GeoPoint(s.getLatitude(), s.getLongitude())));
                                return s;
                            })
                            .sort((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()));
                });
    }

    public Flux<AirportDto> airportsNearStation(String stationId, double closestBy) {
        return stationByIdCached(stationId)
                .flatMapMany(root -> {
                    if (root == null || root.isNull() || root.isMissingNode()) {
                        return Flux.error(new IllegalArgumentException("Station not found: " + stationId));
                    }

                    GeoPoint center;

                    if (root.has("features")) {
                        // GeoJSON
                        JsonNode features = root.path("features");
                        if (!features.isArray() || features.size() == 0) {
                            return Flux.error(new IllegalArgumentException("Station not found: " + stationId));
                        }
                        JsonNode coords = features.get(0).path("geometry").path("coordinates"); // [lon, lat]
                        double lon = coords.get(0).asDouble();
                        double lat = coords.get(1).asDouble();
                        center = new GeoPoint(lat, lon);
                    } else if (root.isArray() && root.size() > 0) {
                        // Simple array
                        StationDto st = mapStationFromArray(root.get(0));
                        center = new GeoPoint(st.getLatitude(), st.getLongitude());
                    } else {
                        return Flux.error(new IllegalArgumentException("Station not found: " + stationId));
                    }

                    double[] bb = bboxAround(center, closestBy);
                    double lonMin = bb[1], latMin = bb[0], lonMax = bb[3], latMax = bb[2];
                    log.info("airportsNearStation({}) bbox(lonMin,latMin,lonMax,latMax) = {},{},{},{}",
                            stationId, lonMin, latMin, lonMax, latMax);

                    return airportsByBboxCached(lonMin, latMin, lonMax, latMax)
                            .flatMapMany(bboxRoot -> {
                                if (bboxRoot.has("features")) {
                                    JsonNode features = bboxRoot.path("features");
                                    log.info("airports features count = {}", features.isArray() ? features.size() : -1);
                                    return parseAirportsFromGeoJson(bboxRoot);
                                } else if (bboxRoot.isArray()) {
                                    log.info("airports array count = {}", bboxRoot.size());
                                    return Flux.fromIterable(bboxRoot).map(AirportStationService::mapAirportFromArray);
                                } else {
                                    return Flux.empty();
                                }
                            })
                            .map(a -> {
                                a.setDistanceKm(distanceKm(center, new GeoPoint(a.getLatitude(), a.getLongitude())));
                                return a;
                            })
                            .sort((x, y) -> Double.compare(x.getDistanceKm(), y.getDistanceKm()));
                });
    }
}
