package com.rsb.user.keycloak;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;

@Component
public class KeycloakTokenProvider {

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private final WebClient webClient = WebClient.builder().build();

    private String cachedToken;
    private Instant expiresAt;

    //synchronized :
    //Ensures only one thread at a time can execute this method.
    //Prevents multiple threads from requesting a new token simultaneously
    //Important because this method updates shared fields:
    //cachedToken, expiresAt
    public synchronized String getToken() {
        //1. Token cache check
        //What this does
        //Checks if:
        //  A token is already cached
        //  Expiry time is known
        //  Current time is before expiry – 30 seconds
        //Why the minusSeconds(30) buffer?
        //  Keycloak tokens expire exactly at expires_in
        //  Network latency / clock drift can cause failures
        //  This 30-second safety buffer avoids using a token that is about to expire
        //Result:
        //If the token is still valid → return it immediately (no HTTP call)
        if (cachedToken != null && expiresAt != null &&
                Instant.now().isBefore(expiresAt.minusSeconds(30))) {
            return cachedToken;
        }

        //2. Request a new token from Keycloak
        //Sends a POST request to Keycloak’s token endpoint
        JsonNode response = webClient.post()
                //Uses the master realm (often used for admin or service clients)
                .uri(baseUrl + "/realms/"+realm+"/protocol/openid-connect/token")
                //OAuth2 token endpoints require form-encoded data, not JSON
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                //Request body (Client Credentials flow)
                //This is the OAuth2 Client Credentials Grant:
                //Field	                                    Meaning
                //grant_type=client_credentials	            Service-to-service authentication
                //client_id	                                Keycloak client
                //client_secret	                            Client secret
                //Used when:
                //  No user is involved
                //  Backend service authenticates itself
                .body(BodyInserters
                        .fromFormData("grant_type", "client_credentials")
                        .with("client_id", clientId)
                        .with("client_secret", clientSecret))
                //Execute request
                //  Sends the request
                //  Converts JSON response to JsonNode
                //  .block() makes it synchronous
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        //3. Cache the token : Extracts the JWT access token
        cachedToken = response.get("access_token").asText();
        //4. Calculate expiry time : expires_in is in seconds
        //Converts it to an absolute timestamp
        //Used later for validity checks
        expiresAt = Instant.now().plusSeconds(response.get("expires_in").asLong());

        return cachedToken;
    }
}
