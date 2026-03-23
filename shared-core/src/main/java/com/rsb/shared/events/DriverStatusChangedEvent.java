package com.rsb.shared.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DriverStatusChangedEvent {
    private String driverId;
    private String userId;
    private String email;
    private String status;   // ONLINE / OFFLINE
    private Long updatedAt;
}

