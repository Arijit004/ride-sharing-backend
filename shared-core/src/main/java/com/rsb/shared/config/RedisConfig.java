package com.rsb.shared.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;


/*
    What This Class Does :
    Without this config:
        Spring uses simple in-memory cache (ConcurrentHashMap)
        Cache disappears when service restarts
        Not shared across instances

    With this config:
        Cache stored in Redis
        Survives restarts
        Shared across microservice replicas
*/



@Configuration
@EnableCaching  //This activates Spring’s caching mechanism. It enables : @Cacheable, @CachePut, @CacheEvict
public class RedisConfig {

    /*
        The CacheManager decides:
            Where cache is stored
            TTL
            Serialization format
            Cache behavior

        Here, we're telling Spring : Use Redis as the cache provider.
    */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()    //This creates base cache settings. By-default : No TTL, JDK serialization (bad), No expiration
                        .entryTtl(Duration.ofSeconds(60))   //Every cached value will expire after 60 seconds.
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new GenericJackson2JsonRedisSerializer())
                        );  //JSON Serialization

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .build();
    }
}




/*
    1. Example of TTL :
        If you cache:
            @Cacheable("ride")
            public Ride getRide(String id)
        Then:
            First call → DB hit
            Value stored in Redis
            Next calls within 60s → Redis hit
            After 60s → Redis deletes it
            Next call → DB hit again
        This prevents stale data living forever.



    2. Importance of JSON Serialization :
        By default, Redis uses Java binary serialization. That is : Hard to debug, Not human readable, Version mismatch prone
        So now Redis stores:
            {
              "id": "ride-123",
              "status": "CREATED",
              "pickupLat": 22.57
            }
        Instead of unreadable binary data.



    3. What Happens Internally When @Cacheable Is Used
        Example:
            @Cacheable(value = "ride", key = "#id")
            public Ride getRide(String id)
        Flow:
            1. Spring checks Redis:
               Key = ride::123
            2. If exists:
               → Deserialize JSON
               → Return object
            3. If not exists:
               → Call method
               → Store result in Redis
               → Return result


*/