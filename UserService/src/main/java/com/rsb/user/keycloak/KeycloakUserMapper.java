package com.rsb.user.keycloak;

import com.rsb.user.entity.User;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

//mapping user from keycloak to user entity...
@Component
public class KeycloakUserMapper {

    public User toUserEntity(Map<String, Object> kcUser) {
        User user = new User();

        user.setId((String) kcUser.get("id"));
        user.setEmail((String) kcUser.get("email"));
        user.setFirstName((String) kcUser.get("firstName"));
        user.setLastName((String) kcUser.get("lastName"));
        user.setRole((String) kcUser.get("roles"));
        user.setActive(Boolean.TRUE.equals(kcUser.get("enabled")));

        //createdTimestamp in Keycloak is epoch millis
        //We’ll handle this correctly below
        Object ts = kcUser.get("createdTimestamp");
        if (ts != null) {
            user.setCreatedAt(
                    Instant.ofEpochMilli(((Number) ts).longValue())
            );
        }


        return user;
    }
}

