package com.rsb.ride.kafka;

import com.rsb.ride.entity.RideAssignment;
import com.rsb.ride.service.RideService;
import com.rsb.shared.events.DriverAssignedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DriverAssignedConsumer {

    private final RideService rideService;

    @KafkaListener(
            topics = "driver.assigned.v1",
            groupId = "ride-service-group"
    )
    public void onDriverAssigned(DriverAssignedEvent driverAssignedEvent) {
        System.out.println("Driver Assigned: " + driverAssignedEvent.getDriverId());
        rideService.saveAssignedRide(driverAssignedEvent);
    }
}
