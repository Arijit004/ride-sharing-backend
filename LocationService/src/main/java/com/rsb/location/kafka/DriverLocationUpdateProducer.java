package com.rsb.location.kafka;

import com.rsb.location.dto.DriverLocationRequest;
import com.rsb.shared.events.DriverLocationUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DriverLocationUpdateProducer {

    private final KafkaTemplate<String, DriverLocationUpdatedEvent> kafkaTemplate;

    public void publishDriverLocationUpdate(DriverLocationRequest driverLocationRequest, String driverId) {
        kafkaTemplate.send(
                "driver.location.updated.v1",
                driverId,
                new DriverLocationUpdatedEvent(driverId, driverLocationRequest.getLatitude(), driverLocationRequest.getLongitude())
        );

    }

}
