package com.rsb.driver.kafka;

import com.rsb.driver.dto.Ride;
import com.rsb.driver.entity.Driver;
import com.rsb.driver.repository.DriverRepository;
import com.rsb.driver.repository.RideAssignmentRepository;
import com.rsb.driver.util.DriverStatus;
import com.rsb.shared.events.RideEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideUpdatesConsumer {

    private final DriverRepository driverRepository;
    private final RideAssignmentRepository rideAssignmentRepository;

    @KafkaListener(
            topics = "ride.completed.v1",
            groupId = "driver-completed-group"
    )
    public void onRideCompleted(RideEvent rideEvent) {
        System.out.println("Ride completed : " + rideEvent);

        rideAssignmentRepository.findByRideId(rideEvent.getId())
                .ifPresentOrElse(assignment -> {
                    driverRepository.findById(assignment.getDriverId())
                            .ifPresent(driver -> {
                                driver.setStatus(DriverStatus.ONLINE);
                                driverRepository.save(driver);
                                System.out.println("Driver status : " + driver.getStatus());
                            });
                }, () -> {
                    System.err.println("No driver assignment found for ride " + rideEvent.getId());
                });
    }




    @KafkaListener(
            topics = "ride.cancelled.v1",
            groupId = "driver-cancelled-group"
    )
    public void onRideCancelled(RideEvent rideEvent) {
        System.out.println("Ride cancelled : "+rideEvent);
        Driver assignedDriver=driverRepository.findById(
                rideAssignmentRepository.findByRideId(
                        rideEvent.getId()).get().getDriverId()
        ).get();
        assignedDriver.setStatus(DriverStatus.ONLINE);
        driverRepository.save(assignedDriver);
        System.out.println("Driver status : "+assignedDriver.getStatus());
    }
}
