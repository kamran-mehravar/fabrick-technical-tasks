package com.fabrick.exercise.task2.controller;

import com.fabrick.exercise.task2.model.AirportDto;
import com.fabrick.exercise.task2.model.StationDto;
import com.fabrick.exercise.task2.service.AirportStationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController

@RequiredArgsConstructor
@RequestMapping("/api/fabrick/v1.0")
public class AirportStationController {

  private final AirportStationService service;

  @GetMapping("/airports/{airportId}/stations")
  public Flux<StationDto> stationsNearAirport(
      @PathVariable String airportId,
      @RequestParam(name="closestBy", defaultValue = "0.0") double closestBy
  ) {
    return service.stationsNearAirport(airportId, closestBy);
  }

  @GetMapping("/stations/{stationId}/airports")
  public Flux<AirportDto> airportsNearStation(
      @PathVariable String stationId,
      @RequestParam(name="closestBy", defaultValue = "0.0") double closestBy
  ) {
    return service.airportsNearStation(stationId, closestBy);
  }
}
