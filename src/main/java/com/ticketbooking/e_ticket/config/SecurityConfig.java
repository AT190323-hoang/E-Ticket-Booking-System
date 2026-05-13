package com.ticketbooking.e_ticket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(
                    "/v1/auth/register",
                    "/v1/auth/login",
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/api/swagger-ui.html",
                    "/api/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v3/api-docs.json",
                    "/api/v3/api-docs/**",
                    "/api/v3/api-docs.json",
                    "/actuator/health",
                    "/actuator/**",
                    "/api/actuator/health",
                    "/api/actuator/**"
                ).permitAll()
                    .requestMatchers(HttpMethod.GET,
                        "/v1/movies/**",
                        "/v1/theaters/**",
                        "/v1/showtimes/**",
                        "/v1/reviews/**",
                        "/api/v1/movies/**",
                        "/api/v1/theaters/**",
                        "/api/v1/showtimes/**",
                        "/api/v1/reviews/**"
                    ).permitAll()
                    .requestMatchers(HttpMethod.POST,
                        "/v1/movies/**",
                        "/v1/theaters/**",
                        "/v1/showtimes/**",
                        "/api/v1/movies/**",
                        "/api/v1/theaters/**",
                        "/api/v1/showtimes/**"
                    ).hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT,
                        "/v1/movies/**",
                        "/v1/theaters/**",
                        "/v1/showtimes/**",
                        "/api/v1/movies/**",
                        "/api/v1/theaters/**",
                        "/api/v1/showtimes/**"
                    ).hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE,
                        "/v1/movies/**",
                        "/v1/theaters/**",
                        "/v1/showtimes/**",
                        "/api/v1/movies/**",
                        "/api/v1/theaters/**",
                        "/api/v1/showtimes/**"
                    ).hasRole("ADMIN")
                    .requestMatchers(
                        "/v1/bookings/**",
                        "/v1/payments/**",
                        "/v1/auth/profile/**",
                        "/api/v1/bookings/**",
                        "/api/v1/payments/**",
                        "/api/v1/auth/profile/**"
                    ).hasAnyRole("USER", "ADMIN")
                    .anyRequest().authenticated()
            )
            .formLogin(form -> form.disable())
                    .httpBasic(httpBasic -> httpBasic.disable())
                    .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
