package com.rsb.ride.dto;

import com.rsb.ride.entity.Ride;
import com.rsb.ride.util.RideStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class RideResponse {

    private String rideId;
    private RideStatus status;

    private Double pickupLat;
    private Double pickupLng;

    private Double dropLat;
    private Double dropLng;

    private Instant createdAt;

    public static RideResponse from(Ride ride) {
        return RideResponse.builder()
                .rideId(ride.getId())
                .status(ride.getStatus())
                .pickupLat(ride.getPickupLat())
                .pickupLng(ride.getPickupLng())
                .dropLat(ride.getDropLat())
                .dropLng(ride.getDropLng())
                .createdAt(ride.getCreatedAt())
                .build();
    }
}
