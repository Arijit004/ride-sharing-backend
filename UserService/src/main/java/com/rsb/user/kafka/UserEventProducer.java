package com.rsb.user.kafka;

import com.rsb.shared.events.UserCreatedEvent;
import com.rsb.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

/*
    once user is created, userCreatedEvent will be pushed to "user.created.v1" topic and the key of event will be user id...
*/

@Component
@RequiredArgsConstructor
public class UserEventProducer {

    private final KafkaTemplate<String, UserCreatedEvent> kafkaTemplate;

    public void publishUserCreated(User user) {
        UserCreatedEvent event = new UserCreatedEvent(
                user.getId().toString(),
                user.getEmail(),
                user.getRole(),
                Instant.now()
        );

        kafkaTemplate.send(
                "user.created.v1",  // topic name
                user.getId().toString(), // ordering key
                event
        );
    }
}