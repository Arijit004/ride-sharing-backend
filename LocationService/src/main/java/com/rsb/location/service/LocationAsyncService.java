package com.rsb.location.service;

import com.rsb.location.dto.DriverLocationRequest;
import com.rsb.location.kafka.DriverLocationUpdateProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationAsyncService {

    private final DriverLocationUpdateProducer driverLocationUpdateProducer;

    @Async("locationExecutor")
    public void publishLocationUpdate(DriverLocationRequest request, String driverId) {

        driverLocationUpdateProducer.publishDriverLocationUpdate(request, driverId);

        System.out.println("Async location event published for driver " + driverId);
    }
}