package com.rsb.driver.kafka;

import com.rsb.driver.service.DriverService;
import com.rsb.shared.events.RideCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideCreatedConsumer {

    private final DriverService driverService;

    @KafkaListener(
            topics = "ride.created.v1",
            groupId = "driver-assignment-group"
    )
    public void onRideCreated(RideCreatedEvent event) {
        System.out.println("Received RideCreatedEvent: "+event);
        driverService.assignDriver(event);
    }
}

