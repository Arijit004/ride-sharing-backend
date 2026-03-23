package com.rsb.user.keycloak;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.rsb.user.dto.LoginDto;
import com.rsb.user.dto.TokenResponse;
import com.rsb.user.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakAdminClient {

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private final WebClient webClient = WebClient.builder().build();
    private final KeycloakTokenProvider tokenProvider;

    public KeycloakAdminClient(KeycloakTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    //This method is called per request. This adds admin bearer token in headers in every request
    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenProvider.getToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    //create user...
    public String createUser(UserDto dto, String password) {
        //Payload construction
        //Equivalent JSON:
        //{
        //  "username": "user@mail.com",
        //  "email": "user@mail.com",
        //  "enabled": true
        //}
        ObjectNode payload = JsonNodeFactory.instance.objectNode();
        payload.put("username", dto.getEmail());
        payload.put("email", dto.getEmail());
        payload.put("firstName", dto.getFirstName());
        payload.put("lastName", dto.getLastName());
        payload.put("enabled", true);

        //Password setup
        //Keycloak requires passwords to be added as credentials array.
        ObjectNode cred = payload.putArray("credentials").addObject();
        cred.put("type", "password");
        cred.put("value", password);
        cred.put("temporary", false);

        //API call
        return webClient.post()
                .uri(baseUrl + "/admin/realms/" + realm + "/users")
                .headers(h -> h.addAll(authHeaders()))
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .map(res -> res.getHeaders().getLocation().getPath().replaceAll(".*/", ""))
                .block();
    }

    //login user...
    public TokenResponse login(LoginDto request) {

        String tokenEndpoint = baseUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("username", request.getEmail());
        form.add("password", request.getPassword());

        return webClient.post()
                .uri(tokenEndpoint)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(TokenResponse.class)
                .block();
    }

    //instead of deleting, we'll disable user in keycloak
    public void disableUser(String userId) {
        Map<String, Object> update = Map.of("enabled", false);

        webClient.put()
                .uri(baseUrl + "/admin/realms/" + realm + "/users/" + userId)
                .headers(h -> h.addAll(authHeaders()))
                .bodyValue(update)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    //enable user in keycloak
    public void enableUser(String userId) {
        Map<String, Object> update = Map.of("enabled", true);

        webClient.put()
                .uri(baseUrl + "/admin/realms/" + realm + "/users/" + userId)
                .headers(h -> h.addAll(authHeaders()))
                .bodyValue(update)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    //find userId by email
    public String findUserIdByEmail(String email) {
        List<Map<String, Object>> users =
                webClient.get()
                        .uri(baseUrl + "/admin/realms/" + realm + "/users?email=" + email)
                        .headers(h -> h.addAll(authHeaders()))
                        .retrieve()
                        .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                        .block();

        if (users == null || users.isEmpty()) return null;
        return (String) users.get(0).get("id");
    }

    //find user/map by email...
    public Map<String, Object> fetchUserByEmail(String email) {
        List<Map<String, Object>> users = webClient.get()
                .uri(baseUrl + "/admin/realms/" + realm + "/users?email=" + email)
                .headers(h -> h.setBearerAuth(tokenProvider.getToken()))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();

        if (users == null || users.isEmpty()) {
            return null;
        }
        return users.get(0); // Keycloak guarantees unique email if configured
    }

    /*
    //assign role to user after creating using user id...
    public void assignRealmRoleToUser(String userId, String roleName) {
        Map<String, Object> role = webClient.get()
                .uri(baseUrl + "/admin/realms/" + realm + "/roles/" + roleName)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + authHeaders())
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        webClient.post()
                .uri(baseUrl + "/admin/realms/" + realm +
                        "/users/" + userId + "/role-mappings/realm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + authHeaders())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Collections.singletonList(role))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
     */

}
