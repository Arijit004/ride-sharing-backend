package com.rsb.driver.kafka;


import com.rsb.driver.entity.Driver;
import com.rsb.shared.events.DriverStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class DriverEventProducer {

    private final KafkaTemplate<String, DriverStatusChangedEvent> kafkaTemplate;

    //status change producer...
    public void publishDriverStatusChanged(Driver driver) {

        DriverStatusChangedEvent event =
                new DriverStatusChangedEvent(
                        driver.getId().toString(),
                        driver.getUserId(),
                        driver.getEmail(),
                        driver.getStatus().name(),
                        Instant.now().toEpochMilli()
                );

        kafkaTemplate.send(
                "driver.status.changed.v1",
                driver.getId().toString(),
                event
        );
    }
}

