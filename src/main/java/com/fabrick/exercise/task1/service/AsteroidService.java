package com.fabrick.exercise.task1.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fabrick.exercise.task1.client.NasaClient;
import com.fabrick.exercise.task1.model.AsteroidPath;
import com.fabrick.exercise.task1.model.CloseApproach;
import com.fabrick.exercise.task1.util.DateUtil;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.*;
import org.springframework.context.annotation.Profile;



@Service
@RequiredArgsConstructor
public class AsteroidService {

    private final NasaClient nasaClient;
    private final Cache<String, Mono<JsonNode>> generalCache;

    private Mono<JsonNode> getAsteroidJsonCached(String asteroidId){
    String key = "t1:neo:" + asteroidId;
   

    System.out.println("---- [Checking] cache for key =" + key);

    return generalCache.get(key, k -> {

        System.out.println("---- [NO Cache ] ------>> =====[calling NASA API for]===== " + asteroidId);
        return nasaClient.lookupNeoById(asteroidId).cache();
    });
    }

    public Flux<AsteroidPath> getPaths(String asteroidId, String fromDate, String toDate) {
        LocalDate from = (fromDate == null || fromDate.isBlank()) ? DateUtil.defaultFrom() : DateUtil.parse(fromDate);
        LocalDate to   = (toDate   == null || toDate.isBlank())   ? DateUtil.defaultTo()   : DateUtil.parse(toDate);

        return getAsteroidJsonCached(asteroidId)
                .flatMapMany(json -> {
                   
                    List<CloseApproach> list = new ArrayList<>();
                    json.path("close_approach_data").forEach(n -> {
                        String d = n.path("close_approach_date").asText(null);
                        String body = n.path("orbiting_body").asText(null);
                        if (d != null && body != null) {
                            list.add(CloseApproach.builder().closeApproachDate(d).orbitingBody(body).build());
                        }
                    });
                    list.sort(Comparator.comparing(c -> DateUtil.parse(c.getCloseApproachDate())));

                 
                    List<CloseApproach> compressed = new ArrayList<>();
                    String last = null;
                    for (CloseApproach c : list) {
                        if (!Objects.equals(last, c.getOrbitingBody())) {
                            compressed.add(c);
                            last = c.getOrbitingBody();
                        }
                    }

                 
                    List<AsteroidPath> paths = new ArrayList<>();
                    for (int i = 0; i < compressed.size() - 1; i++) {
                        CloseApproach a = compressed.get(i);
                        CloseApproach b = compressed.get(i + 1);
                        if (!a.getOrbitingBody().equals(b.getOrbitingBody())) {
                            paths.add(AsteroidPath.builder()
                                    .fromPlanet(a.getOrbitingBody())
                                    .toPlanet(b.getOrbitingBody())
                                    .fromDate(a.getCloseApproachDate())
                                    .toDate(b.getCloseApproachDate())
                                    .build());
                        }
                    }

                  
                    List<AsteroidPath> filtered = new ArrayList<>();
                    for (AsteroidPath p : paths) {
                        LocalDate pf = DateUtil.parse(p.getFromDate());
                        LocalDate pt = DateUtil.parse(p.getToDate());
                        if (!(pt.isBefore(from) || pf.isAfter(to))) {
                            LocalDate nf = pf.isBefore(from) ? from : pf;
                            LocalDate nt = pt.isAfter(to) ? to : pt;
                            filtered.add(AsteroidPath.builder()
                                    .fromPlanet(p.getFromPlanet())
                                    .toPlanet(p.getToPlanet())
                                    .fromDate(DateUtil.fmt(nf))
                                    .toDate(DateUtil.fmt(nt))
                                    .build());
                        }
                    }
                    return Flux.fromIterable(filtered);
                });
    }
}
