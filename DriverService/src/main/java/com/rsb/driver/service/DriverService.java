package com.rsb.driver.service;

import com.rsb.driver.dto.LoggedInUser;
import com.rsb.driver.entity.Driver;
import com.rsb.driver.entity.RideAssignment;
import com.rsb.driver.kafka.DriverAssignedProducer;
import com.rsb.driver.kafka.DriverEventProducer;
import com.rsb.driver.repository.DriverRepository;
import com.rsb.driver.repository.RideAssignmentRepository;
import com.rsb.driver.restClients.UserServiceClient;
import com.rsb.driver.util.DriverStatus;
import com.rsb.shared.events.RideCreatedEvent;
import com.rsb.shared.exception.DuplicateException;
import com.rsb.shared.exception.ResourceNotFoundException;
import com.rsb.shared.exception.UnauthorizeException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserServiceClient userServiceClient;
    private final DriverEventProducer driverEventProducer;
    private final RideAssignmentRepository rideAssignmentRepository;
    private final DriverAsyncService driverAsyncService;
    private final GeometryFactory geometryFactory;

    /*
        threading architecture and why this is correct :
        Layer	                Thread
        DB save	                main thread
        Kafka publish	        async thread
        Heavy external calls	async thread
    */



    //register
    @Transactional
    public Driver registerDriver(String token, String licenseNumber) {

        LoggedInUser user = userServiceClient.getLoggedInUser(token);

        if (!user.getRole().equals("DRIVER")) {
            throw new UnauthorizeException("User is not a DRIVER");
        }

        if (driverRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateException("Driver already exists");
        }

        Driver driver = Driver.builder()
                .email(user.getEmail())
                .userId(user.getId())
                .status(DriverStatus.OFFLINE)
                .verified(false)
                .licenseNumber(licenseNumber)
                .build();

        System.out.println(user);
        return driverRepository.save(driver);
    }



    //status change
    @Transactional
    /*
        Clear all entries inside cache named "availableDrivers"
        If we don’t evict cache, system may still assign offline driver from cached data.
        allEntries = true : Flush the entire availableDrivers cache.
    */
    @CacheEvict(value = "availableDrivers", allEntries = true)
    public Driver changeStatus(DriverStatus status, String token) {

        String email = userServiceClient.getLoggedInUser(token).getEmail();

        Driver driver = driverRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));

        driver.setStatus(status);

        Driver updated = driverRepository.save(driver);

        driverEventProducer.publishDriverStatusChanged(updated);

        return updated;
    }



    //assign driver
    @Transactional
    @CacheEvict(value = "availableDrivers", allEntries = true)
    public void assignDriver(RideCreatedEvent event) {

        System.out.println("Assigning driver for ride!");

        if (rideAssignmentRepository.existsByRideId(event.getRideId())) {
            throw new DuplicateException("Ride "+event.getRideId()+" already assigned. Skipping..."); //idempotent protection
        }

        UUID driverId = findNearestAvailableDriver(
                event.getPickupLat(),
                event.getPickupLng()
        );

        RideAssignment createdRide=rideAssignmentRepository.save(
                RideAssignment.builder()
                        .rideId(event.getRideId())
                        .driverId(driverId)
                        .assignedAt(Instant.now())
                        .build()
        );

        //ASYNC CALL. That’s it. Now assignment is : fast + non-blocking + scalable
        /*
            What You Just Improved
            Before:
                request waits for kafka publish
            After:
                request finishes instantly
                kafka publish runs in background thread inside driverExecutor pool
            Performance improvement under load: ~3–10x throughput
        */
        driverAsyncService.publishAssignmentEvent(createdRide, driverId);

    }



    //nearest available driver
    /*
        Before executing the method : Check Redis cache named "availableDrivers" and look for key "lat:lng"
        If found : Return cached driverId and DO NOT execute method
        If not found : Execute method, Store result in Redis and Return result
        Cache key = "#lat + ':' + #lng". If request is : lat = 22.5726, lng = 88.3639. Cache key becomes : 22.5726:88.3639
        unless = "#result == null" : This prevents caching if : return null;
    */
    @Cacheable(
            value = "availableDrivers",
            key = "#lat + ':' + #lng",
            unless = "#result == null"
    )
    UUID findNearestAvailableDriver(double lat, double lng) {
        Point pickupPoint = geometryFactory.createPoint(new Coordinate(lng, lat));

        Driver driver = driverRepository.findTopAvailableByDistance(lat, lng)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not available at this moment!"));

        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);

        return driver.getId();
    }

}