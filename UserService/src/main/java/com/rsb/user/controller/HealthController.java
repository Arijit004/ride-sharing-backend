package com.rsb.user.controller;

import com.rsb.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final UserService userService;

    @GetMapping
    public String health() {
        userService.testAOP();
        return "User Service is UP";
    }

}
