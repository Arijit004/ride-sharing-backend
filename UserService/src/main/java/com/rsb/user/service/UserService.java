package com.rsb.user.service;

import com.rsb.shared.exception.ResourceNotFoundException;
import com.rsb.shared.exception.UnauthorizeException;
import com.rsb.user.dto.LoginDto;
import com.rsb.user.dto.RegisterDto;
import com.rsb.user.dto.TokenResponse;
import com.rsb.user.entity.User;
import com.rsb.user.keycloak.KeycloakUserService;
import com.rsb.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final KeycloakUserService keycloakUserService;
    private final UserRepository userRepository;

    public String testAOP() {
        return "AOP is working at service layer";
    }

    //register user in both keycloak and local db...
    @CacheEvict(value = "users", allEntries = true)     //Because new user affects findAllUsers()
    @Transactional
    public User registerUser(RegisterDto registerDto) {
        return keycloakUserService.register(registerDto);
    }

    //login
    public TokenResponse loginUser(LoginDto loginDto) {
        return keycloakUserService.login(loginDto);
    }

    //find by email (admin)...
    @Cacheable(
            value = "users",
            key = "#email",
            unless = "#result == null"
    )
    public User findByEmail(String email) {
        String loggedInEmail="";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new UnauthorizeException("Authentication is null");
        }
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            loggedInEmail=jwt.getClaim("email");
        }
        if(!userRepository.findByEmail(loggedInEmail).get().getRole().equalsIgnoreCase("ADMIN")){
            throw new UnauthorizeException("Admin access required!");
        }
        return userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found!"));
    }

    //disable user (admin)...
    @CacheEvict(value = "users", key = "#email")
    public void disableUser(String email) {
        String loggedInEmail="";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new UnauthorizeException("Authentication is null");
        }
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            loggedInEmail=jwt.getClaim("email");
        }
        if(!userRepository.findByEmail(loggedInEmail).get().getRole().equalsIgnoreCase("ADMIN")){
            throw new UnauthorizeException("Admin access required!");
        }
        keycloakUserService.deactivate(email);
    }

    //enable user (admin)...
    @CacheEvict(value = "users", key = "#email")
    public void enableUser(String email) {
        String loggedInEmail="";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new UnauthorizeException("Authentication is null");
        }
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            loggedInEmail=jwt.getClaim("email");
        }
        if(!userRepository.findByEmail(loggedInEmail).get().getRole().equalsIgnoreCase("ADMIN")){
            throw new UnauthorizeException("Admin access required!");
        }
        keycloakUserService.activate(email);
    }

    //find self account...
    @Cacheable(
            value = "users",
            //current method already extracts email, so key: self:#mailid
            key = "'self:' + #root.target.getCurrentUserEmail()",
            unless = "#result == null"
    )
    public User findLoggedInUser() {
        String loggedInEmail="";

        //get context of current logged-in user...
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        //if user context not found in spring security context
        if (authentication == null) {
            throw new UnauthorizeException("Authentication is null");
        }

        // When using oauth2ResourceServer().jwt()
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();

            // Keycloak puts email here
            loggedInEmail=jwt.getClaim("email");
        }

        return userRepository.findByEmail(loggedInEmail).orElseThrow(()->new ResourceNotFoundException("User not found with given mail!"));
    }

    //find all user (admin)...
    @Cacheable(
            value = "users",
            key = "'allUsers'",
            unless = "#result.isEmpty()"
    )
    public List<User> findAllUsers() {
        String loggedInEmail="";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new UnauthorizeException("Authentication is null");
        }
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            loggedInEmail=jwt.getClaim("email");
        }
        if(!userRepository.findByEmail(loggedInEmail).get().getRole().equalsIgnoreCase("ADMIN")){
            throw new UnauthorizeException("Admin access required!");
        }
        return userRepository.findAll();
    }

}
