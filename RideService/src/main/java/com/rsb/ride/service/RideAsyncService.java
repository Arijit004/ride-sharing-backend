package com.rsb.ride.service;

import com.rsb.ride.entity.Ride;
import com.rsb.ride.kafka.RideEventProducer;
import com.rsb.shared.events.RideCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RideAsyncService {

    private final RideEventProducer producer;

    @Async("rideExecutor")
    public void publishRideCreatedEvent(RideCreatedEvent event) {
        try {
            producer.publishRideCreated(event);
        } catch (Exception e) {
            log.error("Failed to publish RideCreatedEvent", e);
        }
    }

    @Async("rideExecutor")
    public void publishRideCompletedEvent(Ride ride) {
        try {
            producer.publishRideCompleted(ride);
        } catch (Exception e) {
            log.error("Failed to publish RideCompletedEvent", e);
        }
    }

    @Async("rideExecutor")
    public void publishRideCancelledEvent(Ride ride) {
        try {
            producer.publishRideCancelled(ride);
        } catch (Exception e) {
            log.error("Failed to publish RideCancelledEvent", e);
        }
    }
}