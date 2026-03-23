package com.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;


//This class configures how Spring Cloud Gateway identifies a client for rate limiting.
//This class tells Spring Gateway : "Use the client's IP address as the key to apply Redis-based rate limiting."
@Configuration
public class RateLimiterConfig {

    //A KeyResolver decides the key used for rate limiting. Think of it as: Who should be rate limited?
    /*
        Examples:
        Key	Rate            limit applied per
        IP address	            Per device
        User ID	            Per logged-in user
        API key	                Per client
        JWT subject	            Per account
    */
    @Bean
    public KeyResolver userKeyResolver() {
        /*
            ServerWebExchange represents the current HTTP request + response context. It contains : Request, Response, Headers, Cookies, Query params, Path, Client IP
            Spring Cloud Gateway uses Reactive programming (WebFlux). So it returns Mono<String> instead of String
            Mono means : A single asynchronous value
        */
        return exchange -> Mono.just(
                //This part extracts the client's IP address
                exchange.getRequest()
                        .getRemoteAddress()
                        .getAddress()
                        .getHostAddress()
        );
    }
}


/*

    How it works with Redis Rate Limiter:
        Earlier in your gateway config you had:
            filters:
              - name: RequestRateLimiter
        Spring internally does this:
            Incoming Request
                    ↓
            KeyResolver executes
                    ↓
            Extract key (IP address)
                    ↓
            Redis checks token bucket for that key
                    ↓
            Allow / Reject request



    Example Flow :
        Client with IP: 192.168.1.10
        makes requests:
            Request 1 → allowed
            Request 2 → allowed
            Request 3 → allowed
            ...
            Request 41 → blocked
        Because your config allowed (check application.yaml): burstCapacity = 40

*/