package com.rsb.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    //filter chain...
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/health", "/rsb/user/login", "/rsb/user/register", "/actuator/**", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-resources/**", "/api-docs/**", "/rsb/user/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth.jwt(withDefaults()));

        return http.build();
    }

    //Role Mapping (CRITICAL)
    //Keycloak puts roles under : realm_access.roles
    //We need converter to fetch role from keycloak and add it to spring security
    @Bean
    JwtAuthenticationConverter jwtAuthConverter() {
        //1. Create JwtGrantedAuthoritiesConverter :
        //This class extracts authorities (roles) from a JWT
        //By default, it:
        //  Reads from scope or scp
        //  Prefixes authorities with SCOPE_
        //But Keycloak does not store roles there, so we override defaults.
        JwtGrantedAuthoritiesConverter rolesConverter = new JwtGrantedAuthoritiesConverter();
        //2. Set authority prefix
        //Why this matters
        //Spring Security:
        //  hasRole("ADMIN") → expects ROLE_ADMIN
        //  hasAuthority("ROLE_ADMIN") → exact match
        //Without this prefix:
        //  You’d get ADMIN
        //  hasRole() would fail
        //This makes Keycloak roles compatible with Spring Security’s role model.
        rolesConverter.setAuthorityPrefix("ROLE_");
        //3. Set roles claim name
        //What this means
        //Your JWT looks like this (Keycloak default):
        //{
        //  "realm_access": {
        //    "roles": ["admin", "user"]
        //  }
        //}
        //Spring Security cannot read nested claims automatically
        //This tells it : “Go to realm_access.roles and treat that list as authorities”
        //Each role becomes:
        //ROLE_admin
        //ROLE_user
        rolesConverter.setAuthoritiesClaimName("realm_access.roles");

        //4. Create JwtAuthenticationConverter
        //Converts a validated JWT into JwtAuthenticationToken
        //Includes:
        //  Principal
        //  Authorities
        //  JWT itself
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        //5. Plug in custom roles converter
        //Replaces default authority extraction
        //Ensures Keycloak realm roles are mapped properly
        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);
        return converter;
    }

}
