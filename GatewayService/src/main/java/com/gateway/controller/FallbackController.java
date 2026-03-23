package com.gateway.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Fallback APIs", description = "Gateway fallback responses")
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @Operation(summary = "User service fallback")
    @GetMapping("/user")
    public String userFallback() {
        return "User Service is unavailable.";
    }

    @Operation(summary = "Driver service fallback")
    @GetMapping("/driver")
    public String driverFallback() {
        return "Driver Service is unavailable.";
    }

    @Operation(summary = "Location service fallback")
    @GetMapping("/location")
    public String locationFallback() {
        return "Location Service is unavailable.";
    }

    @Operation(summary = "Ride service fallback")
    @GetMapping("/ride")
    public String rideFallback() {
        return "Ride Service is unavailable.";
    }
}