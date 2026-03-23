package com.rsb.ride.service;

import com.rsb.ride.dto.CreateRideRequest;
import com.rsb.ride.dto.RideResponse;
import com.rsb.ride.entity.Ride;
import com.rsb.ride.entity.RideAssignment;
import com.rsb.ride.kafka.RideEventProducer;
import com.rsb.ride.repository.RideAssignmentRepository;
import com.rsb.ride.repository.RideRepository;
import com.rsb.ride.util.RideStatus;
import com.rsb.shared.events.DriverAssignedEvent;
import com.rsb.shared.events.RideCreatedEvent;
import com.rsb.shared.exception.DuplicateException;
import com.rsb.shared.exception.ResourceNotFoundException;
import com.rsb.shared.exception.UnauthorizeException;
import com.rsb.shared.util.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RideService {

    private final RideRepository rideRepository;
    private final RideEventProducer producer;
    private final RideAssignmentRepository rideAssignmentRepository;
    private final RideAsyncService rideAsyncService;


    @Transactional
    public RideResponse createRide(CreateRideRequest req) {

        Ride ride = new Ride();
        ride.setUserId(SecurityUtils.getUserId());
        ride.setPickupLat(req.getPickupLat());
        ride.setPickupLng(req.getPickupLng());
        ride.setDropLat(req.getDropLat());
        ride.setDropLng(req.getDropLng());
        ride.setStatus(RideStatus.CREATED);
        ride.setCreatedAt(Instant.now());

        rideRepository.save(ride);

        RideCreatedEvent rideCreatedEvent=RideCreatedEvent.builder()
                .rideId(ride.getId())
                .userEmail(SecurityUtils.getCurrentUserEmail())
                .pickupLat(ride.getPickupLat())
                .pickupLng(ride.getPickupLng())
                .createdAt(Instant.now())
                .build();

        rideAsyncService.publishRideCreatedEvent(rideCreatedEvent);

        return RideResponse.from(ride);
    }


    @Transactional
    @CacheEvict(value = "rides", key = "#driverAssignedEvent.rideId")
    public void saveAssignedRide(DriverAssignedEvent driverAssignedEvent) {
        //idempotency/avoid duplicate...
        if(rideAssignmentRepository.existsByRideId(driverAssignedEvent.getRideId())) {
            throw new DuplicateException("Ride "+driverAssignedEvent.getRideId()+" already assigned! Skipping...");
        }
        //saving another copy of rideAssignment inside rideService...
        rideAssignmentRepository.save(new RideAssignment(driverAssignedEvent.getRideId(), driverAssignedEvent.getDriverId()));

        //updating status of ride...
        Ride existingRide=rideRepository.findById(driverAssignedEvent.getRideId()).get();
        existingRide.setStatus(RideStatus.DRIVER_ASSIGNED);
        rideRepository.save(existingRide);
    }


    //get ride...
    @Cacheable(
            value = "rides",
            key = "#id",
            unless = "#result == null"
    )
    public Ride getRide(String id){
        return rideRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Ride not found with id: "+id));
    }

    //complete ride...
    @Transactional
    @CacheEvict(value = "rides", key = "#id")
    public Ride completeRide(String id){
        Ride ride=rideRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Ride not found with id: "+id));
        //if driver isn't assigned, user can't mark it complete...
        //we can also add role based access. only driver can mark ride as complete...
        if(ride.getStatus() != RideStatus.DRIVER_ASSIGNED) {
            throw new ResourceNotFoundException("Driver isn't assigned yet for the ride : "+ride.getId());
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride=rideRepository.save(ride);
        //producing this so that we can change status of driver again...
        rideAsyncService.publishRideCompletedEvent(ride);
        return ride;
    }

    //cancel ride...
    @Transactional
    @CacheEvict(value = "rides", key = "#id")
    public Ride cancelRide(String id){
        Ride ride=rideRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Ride not found with id: "+id));
        //if ride is assigned to driver, then only we'll send it to driver service...
        if (ride.getStatus() == RideStatus.DRIVER_ASSIGNED) {
            ride.setStatus(RideStatus.CANCELLED);
            ride=rideRepository.save(ride);
            rideAsyncService.publishRideCancelledEvent(ride);
        }
        else {
            ride.setStatus(RideStatus.CANCELLED);
            ride = rideRepository.save(ride);
        }
        return ride;
    }

}
