package com.rsb.location.service;

import com.rsb.location.dto.DriverLocationRequest;
import com.rsb.location.dto.NearbyDriverResponse;
import com.rsb.location.kafka.DriverLocationUpdateProducer;
import com.rsb.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final RedisTemplate<String, String> redisTemplate;
    private final DriverLocationUpdateProducer driverLocationUpdateProducer;
    private final LocationAsyncService locationAsyncService;


    //This key represents : “All currently available drivers with their last known location” (check DriverStatusEventListener for more explanation)
    private static final String KEY = "drivers:available";

    /*
        Updating driver location :
            This executes : GEOADD drivers:available <lng> <lat> <driverId>
    */
    @CacheEvict(value = "nearbyDrivers", allEntries = true)
    public void updateLocation(String driverId, double lat, double lng) {
        //1. Update Redis immediately (very fast)
        redisTemplate.opsForGeo().add(KEY, new Point(lng, lat), driverId);
        // ️2. Publish event asynchronously (in a different thread)
        locationAsyncService.publishLocationUpdate(new DriverLocationRequest(lat, lng), driverId);
    }


    /*
        Finding nearby drivers :
            Inputs : Rider location, Search radius (in KM)
    */
    @Cacheable(
            value = "nearbyDrivers",
            key = "#lat + ':' + #lng + ':' + #radiusKm",
            unless = "#result == null || #result.isEmpty()"
    )
    public List<NearbyDriverResponse> findNearby(double lat, double lng, double radiusKm) {
        /*
            This translates to : GEORADIUS drivers:available <lng> <lat> <radiusKm> km
            Redis does :
                Geohash filtering, Distance calculation, Returns all matching drivers
                O(log N) — insanely fast even with 100k+ drivers.
        */
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo().radius(
                KEY, new Circle(new Point(lng, lat), new Distance(radiusKm, Metrics.KILOMETERS)),
                RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeDistance()
        );

        List<NearbyDriverResponse> drivers = results.getContent().stream()
                .map(r -> new NearbyDriverResponse(
                        r.getContent().getName(), r.getDistance().getValue()
                ))
                .toList();
        if(drivers.isEmpty()) {
            throw new ResourceNotFoundException("No nearby drivers available!");
        }
        return drivers;
    }
}
