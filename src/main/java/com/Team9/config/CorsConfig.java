package com.Team9.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    private static final String LOCAL_FRONTEND = "http://localhost:8085";

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String frontendOrigin = System.getenv("CAREFLOW_CORS_ALLOWED_ORIGIN");
        if (frontendOrigin == null || frontendOrigin.isBlank()) {
            frontendOrigin = LOCAL_FRONTEND;
        }

        registry.addMapping("/api/**")
                .allowedOrigins(frontendOrigin.trim())
                .allowedMethods("GET", "POST", "PUT", "OPTIONS")
                .allowedHeaders("Content-Type", "Accept");
    }
}
