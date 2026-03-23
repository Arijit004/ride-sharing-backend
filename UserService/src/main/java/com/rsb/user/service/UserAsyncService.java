package com.rsb.user.service;

import com.rsb.user.entity.User;
import com.rsb.user.kafka.UserEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAsyncService {

    private final UserEventProducer userEventProducer;

    @Async("userExecutor")
    public void publishUserCreated(User user) {
        try {
            userEventProducer.publishUserCreated(user);
        } catch (Exception e) {
            log.error("Failed to publish UserCreatedEvent for user: {}", user.getEmail(), e);
        }
    }
}