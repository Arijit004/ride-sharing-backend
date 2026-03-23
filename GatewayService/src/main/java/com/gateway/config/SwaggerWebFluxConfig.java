package com.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.ResourceHandlerRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/*
    DISCLAIMER
    Many things aren't required like this config if we follow proper endpoint and dependency mapping what we did in Ecommerce project (ProgrammingTechie)
    Here gateway swagger ui endpoint isn't working only even though qpi-docs endpoint is working. except that everything is working.
    other services ui and api-docs both endpoints are working. api aggregating is also working as we can call those endpoints from gateway port
*/



@Configuration
public class SwaggerWebFluxConfig implements WebFluxConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/");

        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}