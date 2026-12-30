package com.university.placement.application.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Value("${app.internal-service-key}")
    private String internalServiceKey;

    @Bean
    public RequestInterceptor internalServiceRequestInterceptor() {
        return template -> template.header("X-Internal-Service-Key", internalServiceKey);
    }
}
