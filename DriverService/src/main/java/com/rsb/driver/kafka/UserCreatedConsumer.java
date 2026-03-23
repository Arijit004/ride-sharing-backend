package com.rsb.driver.kafka;

import com.rsb.driver.entity.Driver;
import com.rsb.driver.repository.DriverRepository;
import com.rsb.driver.util.DriverStatus;
import com.rsb.shared.events.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


/*
    once user is registered and pushed in kafka topic "user.created.v1" from user service, here it'll be consumed and checked if the role is driver or not
    if role is driver, then we'll check if it already exists or not in db. if it doesn't, then we'll create driver
    this is event driven, means once user register with driver role, above operations will execute accordingly without doing anything as this consume method will execute automatically
*/

@Component
@RequiredArgsConstructor
public class UserCreatedConsumer {

    private final DriverRepository driverRepository;

    @KafkaListener(topics = "user.created.v1")
    public void handle(UserCreatedEvent event) {

        if (!"DRIVER".equalsIgnoreCase(event.getRole())) {
            return;
        }

        // idempotency
        //Idempotency means: Processing the same event multiple times results in the same final state as processing it once.
        //In other words:
        //  Kafka may deliver a message more than once
        //  Your system must not break or duplicate data
        if (driverRepository.existsByEmail(event.getEmail())) {
            return;
        }

        Driver driver = Driver.builder()
                .email(event.getEmail())
                .userId(event.getUserId())
                .status(DriverStatus.OFFLINE)
                .verified(false)
                .build();

        System.out.println("Driver registered -> " + driver);
        driverRepository.save(driver);
    }
}

