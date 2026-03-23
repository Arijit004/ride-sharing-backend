package com.rsb.location.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

//renaming this config bean to "locationRedisConfig"
@Configuration("locationRedisConfig")
public class RedisConfig {

    /*
        What this does :
            Creates a connection factory for Redis
            Uses Lettuce (the default + recommended Redis client)
        Important details of LettuceConnectionFactory :
            Thread-safe
            Non-blocking (Netty-based)
            Preferred over Jedis in modern Spring apps
            async redis client
        Hidden default - Since you didn’t pass host/port :
            host = localhost
            port = 6379
    */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory();
    }


    /*
        Spring injects RedisConnectionFactory automatically which is coming from above bean. so :
            Redis client = Lettuce
            Connection reuse + pooling handled for you
        RedisTemplate is the main abstraction Spring provides for Redis :
            Everything goes through this : opsForValue(), opsForHash(), opsForList(), opsForSet(), opsForGeo() ← you’ll use this later
    */
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        return template;
    }
}