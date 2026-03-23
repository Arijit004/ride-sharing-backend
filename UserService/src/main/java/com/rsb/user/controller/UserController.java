package com.rsb.user.controller;

import com.rsb.user.dto.LoginDto;
import com.rsb.user.dto.RegisterDto;
import com.rsb.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rsb/user")
@Tag(name = "User APIs", description = "Operations related to users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //register...
    @Operation(summary = "Register new user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "404", description = "User isn't registered in keycloak"),
            @ApiResponse(responseCode = "409", description = "User with this mail id already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody RegisterDto registerDto) {
        return new ResponseEntity<>(userService.registerUser(registerDto), HttpStatus.CREATED);
    }

    //login...
    @Operation(summary = "User login")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User logged in successfully"),
            @ApiResponse(responseCode = "404", description = "User isn't registered in keycloak"),
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDto loginDto) {
        return ResponseEntity.ok(userService.loginUser(loginDto));
    }

    //get by email...
    @Operation(summary = "Fetch user details by mail id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User fetched successfully"),
            @ApiResponse(responseCode = "401", description = "You're not authorized as admin access is required"),
            @ApiResponse(responseCode = "404", description = "User with this mail id not found")
    })
    @GetMapping
    public ResponseEntity<?> getUser(@RequestParam String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    //soft delete/disable...
    @Operation(summary = "Disabling user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User disabled successfully"),
            @ApiResponse(responseCode = "401", description = "You're not authorized as admin access is required")
    })
    @DeleteMapping
    public ResponseEntity<?> deleteUser(@RequestParam String email) {
        userService.disableUser(email);
        return ResponseEntity.ok("User has been disabled");
    }

    //reactivate...
    @Operation(summary = "Enabling user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User enabled successfully"),
            @ApiResponse(responseCode = "401", description = "You're not authorized as admin access is required")
    })
    @PutMapping
    public ResponseEntity<?> updateUser(@RequestParam String email) {
        userService.enableUser(email);
        return ResponseEntity.ok("User has been enabled");
    }

    //find self/logged in...
    @Operation(summary = "Fetch user details from authentication context")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User fetched successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication context/jwt is required"),
            @ApiResponse(responseCode = "404", description = "User with this mail id not found")
    })
    @GetMapping("/self")
    public ResponseEntity<?> getSelf() {
        return ResponseEntity.ok(userService.findLoggedInUser());
    }

    //find all users...
    @Operation(summary = "Fetch all user details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users fetched successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication context/jwt and admin access is required")
    })
    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

}
