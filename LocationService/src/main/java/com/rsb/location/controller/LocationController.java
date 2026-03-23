package com.rsb.location.controller;

import com.rsb.location.dto.DriverLocationRequest;
import com.rsb.location.dto.NearbyDriverResponse;
import com.rsb.location.service.LocationService;
import com.rsb.location.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rsb/location")
@Tag(name = "Location APIs", description = "Operations related to locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @Operation(summary = "Update location of driver")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location updated successfully")
    })
    @PostMapping("/update")
    public void updateLocation(@RequestBody DriverLocationRequest request) {

        String driverId = SecurityUtils.getCurrentUserId();

        locationService.updateLocation(
                driverId,
                request.getLatitude(),
                request.getLongitude()
        );
    }

    @Operation(summary = "Find nearby drivers based on location")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Driver found"),
            @ApiResponse(responseCode = "404", description = "Driver not found")
    })
    @GetMapping("/nearby")
    public List<NearbyDriverResponse> nearby(@RequestParam double lat, @RequestParam double lng, @RequestParam double radiusKm) {
        return locationService.findNearby(lat, lng, radiusKm);
    }
}
