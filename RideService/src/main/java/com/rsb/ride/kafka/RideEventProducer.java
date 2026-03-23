package com.rsb.ride.kafka;

import com.rsb.ride.entity.Ride;
import com.rsb.shared.events.RideCreatedEvent;
import com.rsb.shared.events.RideEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    //ride created producer...
    public void publishRideCreated(RideCreatedEvent rideCreatedEvent) {
        kafkaTemplate.send(
                "ride.created.v1",
                rideCreatedEvent.getRideId().toString(),        //key = idempotency+ordering
                rideCreatedEvent
        );
    }

    //ride complete producer...
    public void publishRideCompleted(Ride ride) {
        RideEvent rideEvent = new RideEvent(ride.getId(), ride.getUserId());
        kafkaTemplate.send(
                "ride.completed.v1",
                ride.getId(),
                rideEvent
        );
    }

    //ride cancel producer...
    public void publishRideCancelled(Ride ride) {
        RideEvent rideEvent = new RideEvent(ride.getId(), ride.getUserId());
        kafkaTemplate.send(
                "ride.cancelled.v1",
                ride.getId(),
                rideEvent
        );
    }

}
