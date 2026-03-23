package com.rsb.driver.kafka;

import com.rsb.driver.entity.Driver;
import com.rsb.driver.repository.DriverRepository;
import com.rsb.shared.events.DriverLocationUpdatedEvent;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DriverLocationUpdateConsumer {

    private final DriverRepository driverRepository;
    private final GeometryFactory geometryFactory;

    @Transactional
    @KafkaListener(topics = "driver.location.updated.v1", groupId = "driver-service")
    public void handleLocationUpdate(DriverLocationUpdatedEvent event) {
        System.out.println("Received driver location update event : "+event.getDriverId());
        Driver driver = driverRepository.findByUserId(event.getDriverId())
                .orElseThrow();

        Point location=geometryFactory.createPoint(new Coordinate(event.getLng(), event.getLat()));
        location.setSRID(4326);
        driver.setLocation(location);
        driverRepository.save(driver);
    }

}
