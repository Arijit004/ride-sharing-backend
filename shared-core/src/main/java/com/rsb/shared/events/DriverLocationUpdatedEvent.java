package com.rsb.shared.events;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DriverLocationUpdatedEvent {
    private String driverId;
    private Double lat;
    private Double lng;
}
