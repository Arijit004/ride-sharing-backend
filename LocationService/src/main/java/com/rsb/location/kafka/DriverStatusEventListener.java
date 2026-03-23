package com.rsb.location.kafka;

import com.rsb.shared.events.DriverStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
/*
    This is a Kafka event consumer whose job is to :
        React to driver status changes and keep Redis GEO data in sync
        Specifically :
            If a driver goes OFFLINE
            Remove them from available drivers geo index
*/
public class DriverStatusEventListener {

    private final RedisTemplate<String, String> redisTemplate;

    //Redis GEO key, which represents "drivers:available"
    /*
        Under the hood, Redis stores this as a Sorted Set (ZSET) :
            Member → driverId
            Score → geohash (latitude/longitude encoded)
        So conceptually :
            drivers:available
             ├── driver-101 → (lat, lon)
             ├── driver-202 → (lat, lon)
             └── driver-303 → (lat, lon)
    */
    private static final String KEY = "drivers:available";

    /*
        What Spring Kafka handles for you :
            Subscribes to topic driver.status.changed.v1
            Polls Kafka continuously
            Deserializes JSON → DriverStatusChangedEvent
            Calls this method for each message
            Commits offsets (auto, unless changed)
    */
    @KafkaListener(topics = "driver.status.changed.v1")
    public void consume(DriverStatusChangedEvent event) {
        /*
            Business logic: OFFLINE handling, meaning:
                Driver is no longer available
                They will not appear in nearby driver searches / Redis GEO removal
                Matching logic stays clean and fast
        */
        System.out.println("Received driver status changed event: " + event.getUserId());
        if ("OFFLINE".equalsIgnoreCase(event.getStatus())) {
            //This translates to Redis command : ZREM drivers:available <driverId>
            redisTemplate.opsForGeo().remove(KEY, event.getUserId());
        }
    }
}
