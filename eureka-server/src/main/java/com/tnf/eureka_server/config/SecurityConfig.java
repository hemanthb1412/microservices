package com.tnf.eureka_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Eureka's REST API is served by a Jersey servlet, so string path
        // matchers like "/eureka/**" do not reliably match its write endpoints
        // under Spring Security 6 (registration/heartbeat would 401 while the
        // registry fetch passed). Require auth uniformly instead; every client
        // authenticates via credentials embedded in its defaultZone URL.
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated())
                .httpBasic(httpBasic -> {});
        return http.build();
    }

}
