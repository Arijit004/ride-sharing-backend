package com.rsb.ride.entity;

import com.rsb.ride.util.RideStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "rides")
@Data
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String userId;

    private Double pickupLat;
    private Double pickupLng;

    private Double dropLat;
    private Double dropLng;

    @Enumerated(EnumType.STRING)
    private RideStatus status;

    private Instant createdAt;
}
