package com.rsb.driver.restClients;

import com.rsb.driver.dto.LoggedInUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final WebClient webClient;

    @Value("${user.service.base-url}")
    private String userServiceBaseUrl;

    public LoggedInUser getLoggedInUser(String token) {

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        return webClient.get()
                .uri(userServiceBaseUrl + "/rsb/user/self")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                /*
                .onStatus(
                        status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .map(body -> {
                                    System.out.println("🔥 UserService 5xx BODY: " + body);
                                    return new RuntimeException(body);
                                })
                )*/
                .bodyToMono(LoggedInUser.class)
                .block();
    }

}
