package com.rsb.driver.controller;

import com.rsb.driver.entity.Driver;
import com.rsb.driver.service.DriverService;
import com.rsb.driver.util.DriverStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rsb/drivers")
@Tag(name = "Driver APIs", description = "Operations related to drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @Operation(summary = "Register new driver")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Driver registered successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized to register a driver"),
            @ApiResponse(responseCode = "409", description = "Driver already exists")
    })
    @PostMapping("/register")
    public Driver register(@RequestHeader("Authorization") String token, @RequestParam String licenseNumber) {
        return driverService.registerDriver(token, licenseNumber);
    }


    @Operation(summary = "Change driver status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Driver status changed successfully"),
            @ApiResponse(responseCode = "404", description = "Driver not found")
    })
    @PatchMapping("/status")
    public Driver changeStatus(@RequestParam DriverStatus status, @RequestHeader("Authorization") String token) {
        return driverService.changeStatus(status, token);
    }

}

