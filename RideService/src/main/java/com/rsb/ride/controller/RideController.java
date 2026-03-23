package com.rsb.ride.controller;

import com.rsb.ride.dto.CreateRideRequest;
import com.rsb.ride.dto.RideResponse;
import com.rsb.ride.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rsb/rides")
@Tag(name = "Ride APIs", description = "Operations related to ride")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;

    @Operation(summary = "Create new ride")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ride created successfully")
    })
    @PostMapping
    public ResponseEntity<?> createRide(@RequestBody CreateRideRequest request) {
        return new ResponseEntity<>(rideService.createRide(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Complete a ride")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ride created successfully"),
            @ApiResponse(responseCode = "404", description = "Ride not found")
    })
    @PutMapping
    public ResponseEntity<?> completeRide(@RequestParam String id){
        return new ResponseEntity<>(rideService.completeRide(id), HttpStatus.OK);
    }

    @Operation(summary = "Cancel a ride")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ride canceled successfully"),
            @ApiResponse(responseCode = "404", description = "Ride not found")
    })
    @DeleteMapping
    public ResponseEntity<?> cancelRide(@RequestParam String id){
        return new ResponseEntity<>(rideService.cancelRide(id), HttpStatus.OK);
    }
}

