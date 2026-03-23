package com.rsb.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "ride_assignments",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "ride_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideAssignment {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "ride_id", nullable = false, unique = true)
    private String rideId;

    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    private Instant assignedAt = Instant.now();

    public RideAssignment(String rideId, UUID driverId) {
        this.rideId = rideId;
        this.driverId = driverId;
    }
}