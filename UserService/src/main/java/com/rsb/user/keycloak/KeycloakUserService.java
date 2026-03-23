package com.rsb.user.keycloak;

import com.rsb.shared.exception.DuplicateException;
import com.rsb.shared.exception.ResourceNotFoundException;
import com.rsb.user.dto.LoginDto;
import com.rsb.user.dto.RegisterDto;
import com.rsb.user.dto.TokenResponse;
import com.rsb.user.dto.UserDto;
import com.rsb.user.entity.User;
import com.rsb.user.kafka.UserEventProducer;
import com.rsb.user.repository.UserRepository;
import com.rsb.user.service.UserAsyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeycloakUserService {

    private final KeycloakAdminClient adminClient;
    private final KeycloakUserMapper userMapper;
    private final UserRepository userRepository;
    private final UserEventProducer userEventProducer;
    private final UserAsyncService userAsyncService;

    //register in keycloak and localdb...
    public User register(RegisterDto registerDto) {
        if(userRepository.findByEmail(registerDto.getEmail()).isPresent()) {
            throw new DuplicateException("Email already exists");
        }

        //register in keycloak...
        UserDto userDto = new UserDto();
        userDto.setEmail(registerDto.getEmail());
        userDto.setFirstName(registerDto.getFirstName());
        userDto.setLastName(registerDto.getLastName());
        userDto.setEnabled(true);
        String registeredUserId=adminClient.createUser(userDto, registerDto.getPassword());

        //assigning role...
        // default role safety
        //String role = registerDto.getRole() == null ? "ROLE_USER" : "ROLE_" + registerDto.getRole().toUpperCase();
        //adminClient.assignRealmRoleToUser(registeredUserId, role);

        //fetch from keycloak using email. throw exception if not found...
        Map<String, Object> kcUser=adminClient.fetchUserByEmail(registerDto.getEmail());
        if (kcUser == null) {
            throw new ResourceNotFoundException(
                    "User not found in Keycloak with email: " + registerDto.getEmail()
            );
        }
        //mapped with user entity...
        User user = userMapper.toUserEntity(kcUser);
        //setting role...
        user.setRole(registerDto.getRole());
        //saved in local db
        User savedUser=userRepository.save(user);
        //producing async kafka event...
        userAsyncService.publishUserCreated(savedUser);
        return savedUser;
    }

    //login...
    public TokenResponse login(LoginDto loginDto){
        TokenResponse tokenResponse=adminClient.login(loginDto);
        if(tokenResponse==null){
            throw new ResourceNotFoundException("Credential not found");
        }
        return tokenResponse;
    }

    //find by email...
    public User findByEmail(String email) {
        Map<String, Object> kcUser=adminClient.fetchUserByEmail(email);
        if (kcUser == null) {
            throw new ResourceNotFoundException(
                    "User not found in Keycloak with email: " + email
            );
        }
        return userMapper.toUserEntity(kcUser);
    }

    //disable user in keycloak and local db
    public void deactivate(String email) {
        String userId = adminClient.findUserIdByEmail(email);
        if (userId == null) {
            throw new ResourceNotFoundException("User not found");
        }
        adminClient.disableUser(userId);

        Map<String, Object> kcUser=adminClient.fetchUserByEmail(email);
        if (kcUser == null) {
            throw new ResourceNotFoundException(
                    "User not found in Keycloak with email: " + email
            );
        }
        User user = userMapper.toUserEntity(kcUser);
        user.setActive(false);

        userRepository.save(user);
    }

    //activate user in keycloak and local db
    public void activate(String email) {
        String userId = adminClient.findUserIdByEmail(email);
        if (userId == null) {
            throw new ResourceNotFoundException("User not found");
        }
        adminClient.enableUser(userId);

        Map<String, Object> kcUser=adminClient.fetchUserByEmail(email);
        if (kcUser == null) {
            throw new ResourceNotFoundException(
                    "User not found in Keycloak with email: " + email
            );
        }
        User user = userMapper.toUserEntity(kcUser);
        user.setActive(false);

        userRepository.save(user);
    }
}
