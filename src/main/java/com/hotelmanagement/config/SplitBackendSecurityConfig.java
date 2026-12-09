//package com.hotelmanagement.config;
//
//import jakarta.servlet.DispatcherType;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@Profile("split-backend")
//class SplitBackendSecurityConfig {
//    @Bean
//    SecurityFilterChain recordsSecurity(HttpSecurity http) throws Exception {
//        return http
//            .csrf(csrf -> csrf.ignoringRequestMatchers("/records", "/records/**"))
//            .authorizeHttpRequests(auth -> auth
//                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
//                .requestMatchers("/records", "/records/**").permitAll()
//                .anyRequest().denyAll())
//            .build();
//    }
//}
package com.hotelmanagement.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("split-backend")
class SplitBackendSecurityConfig {
    @Bean
    SecurityFilterChain recordsSecurity(HttpSecurity http) throws Exception {
        return http
                // 1. Disable CSRF for your API endpoints
                .csrf(csrf -> csrf.ignoringRequestMatchers("/records", "/records/**", "/api/**"))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // 2. Permit requests to /records AND /api/**
                        .requestMatchers("/records", "/records/**", "/api/**").permitAll()
                        .anyRequest().denyAll())
                .build();
    }
}