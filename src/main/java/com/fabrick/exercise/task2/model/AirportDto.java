package com.fabrick.exercise.task2.model;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirportDto {
    private String id;
    private String name;
    private String state;
    private String country;
    private double latitude;
    private double longitude;
    private double elevation;
    private Double distanceKm; 
}
