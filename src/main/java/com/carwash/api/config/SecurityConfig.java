package com.carwash.api.config;

import com.carwash.api.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    private final CorsConfigurationSource corsConfigurationSource;

    @Value("${app.swagger.enabled:true}")
    private boolean swaggerEnabled;

    @Value("${app.version1.enabled:false}")
    private boolean version1Enabled;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> {
                if (version1Enabled) {
                    auth.requestMatchers("/auth/forgot-password", "/auth/reset-password").permitAll();
                    auth.requestMatchers("/appointments/my/*/reschedule", "/appointments/my/*/pay").authenticated();
                } else {
                    auth.requestMatchers("/auth/forgot-password", "/auth/reset-password").denyAll();
                    auth.requestMatchers("/appointments/my/*/reschedule", "/appointments/my/*/pay").denyAll();
                }
                auth.requestMatchers("/auth/**").permitAll();
                // Herkese açık GET endpoint'leri
                auth.requestMatchers(HttpMethod.GET, "/services/**").permitAll();
                auth.requestMatchers(HttpMethod.GET, "/settings/**").permitAll();
                auth.requestMatchers(HttpMethod.GET, "/appointments/available-slots").permitAll();
                auth.requestMatchers(HttpMethod.GET, "/admin/closed-dates").permitAll(); // Kapalı günleri herkes görebilir
                // Swagger — sadece enabled ise açık
                if (swaggerEnabled) {
                    auth.requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/api-docs/**",
                        "/v3/api-docs/**"
                    ).permitAll();
                }
                if (version1Enabled) {
                    auth.requestMatchers("/admin/**").hasRole("ADMIN");
                } else {
                    auth.requestMatchers("/admin/**").denyAll();
                }
                // Geri kalanlar JWT gerektirir
                auth.anyRequest().authenticated();
            })
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
