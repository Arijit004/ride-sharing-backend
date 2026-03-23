package com.rsb.user.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {
    @Bean
    public OpenAPI driverServiceAPI(){
        return new OpenAPI()
                .info(new Info().title("User Service API")
                        .description("This is the rest APIs for user service")
                        .version("v1.0")
                        .license(new License().name("Apache 2.0"))
                )
                .externalDocs(new ExternalDocumentation()
                        .description("You can refer to the User Service Wiki Documentation")
                        .url("http://user-service-dummy-url.com/docs")
                );
    }
}
