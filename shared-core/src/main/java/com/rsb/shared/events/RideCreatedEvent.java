package com.rsb.shared.events;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RideCreatedEvent {

    private String rideId;
    private String userEmail;

    private double pickupLat;
    private double pickupLng;

    private Instant createdAt;
}
