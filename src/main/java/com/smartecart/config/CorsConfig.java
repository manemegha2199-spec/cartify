package com.smartecart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        config.setAllowCredentials(true); // Allows the token to be sent
        config.addAllowedOrigin("http://localhost:3000"); // Your React app
        config.addAllowedHeader("*"); // Allow all headers (including Authorization)
        config.addAllowedMethod("*"); // Allow GET, POST, PUT, DELETE, OPTIONS
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}