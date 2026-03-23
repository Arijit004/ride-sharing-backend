package com.rsb.location.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NearbyDriverResponse {
    private String driverId;
    private double distanceKm;
}
