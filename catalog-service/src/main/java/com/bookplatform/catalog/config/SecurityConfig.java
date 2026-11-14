package com.bookplatform.catalog.config;

import com.bookplatform.common.openapi.OpenApiConstants;
import com.bookplatform.common.security.JwtAuthFilter;
import com.bookplatform.common.security.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(OpenApiConstants.SWAGGER_PATHS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/books", "/api/books/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/stores", "/api/stores/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/stores").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/books/upload/template").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/inventory/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/stores/*/books").hasAnyRole("ADMIN", "STORE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/books").hasAnyRole("ADMIN", "STORE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/books/bulk").hasAnyRole("ADMIN", "STORE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/books/*").hasAnyRole("ADMIN", "STORE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/books/*").hasAnyRole("ADMIN", "STORE_ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
    public JwtAuthFilter jwtAuthFilter(JwtTokenProvider jwtTokenProvider) {
        return new JwtAuthFilter(jwtTokenProvider);
    }
}
