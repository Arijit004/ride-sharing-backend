package com.rsb.driver.kafka;

import com.rsb.driver.entity.Driver;
import com.rsb.driver.entity.RideAssignment;
import com.rsb.shared.events.DriverAssignedEvent;
import com.rsb.shared.events.DriverStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DriverAssignedProducer {

    private final KafkaTemplate<String, DriverAssignedEvent> kafkaTemplate;

    //driver assigned producer...
    public void publishDriverAssigned(RideAssignment rideAssignment, UUID driverId) {
        kafkaTemplate.send(
                "driver.assigned.v1",
                rideAssignment.getRideId().toString(),
                new DriverAssignedEvent(driverId, rideAssignment.getRideId())
        );
    }
}
