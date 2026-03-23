package com.rsb.driver.service;

import com.rsb.driver.entity.RideAssignment;
import com.rsb.driver.kafka.DriverAssignedProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;


/*
    Purpose of DriverAsyncService : This service publishes a Kafka event asynchronously when a driver is assigned to a ride.
    Meaning:
        Ride gets assigned
        API responds immediately
        Kafka event publishing happens in background
        Request thread is not blocked
*/


@Service
@RequiredArgsConstructor
@Slf4j
public class DriverAsyncService {

    //Kafka producer component
    private final DriverAssignedProducer driverAssignedProducer;

    /*
        What @Async("driverExecutor") does:
            Spring intercepts this method call.
            Instead of executing it in the current thread:
                It submits it to driverExecutor thread pool.
                This method runs in background thread/driverExecutor.
    */
    @Async("driverExecutor")
    public void publishAssignmentEvent(RideAssignment assignment, UUID driverId) {
        /*
            Runtime Flow (Very Important)
            Imagine this happens inside your main assignment logic:
            driverAsyncService.publishAssignmentEvent(assignment, driverId);
            Without @Async:
                Request thread
                   ↓
                Publish to Kafka
                   ↓
                Wait for broker ack
                   ↓
                Return response

                API becomes slower.

            With @Async:
                Request thread
                   ↓
                Submit task to driverExecutor
                   ↓
                Return response immediately

                driver-async-1 thread
                   ↓
                Publish to Kafka

                Much faster response time.
        */
        try {
            driverAssignedProducer.publishDriverAssigned(assignment, driverId);
            System.out.println("Async event published for ride " + assignment.getRideId());
        }
        catch (Exception e) {
            log.error("Failed to publish RideAssignmentEvent", e);
        }
    }
}
