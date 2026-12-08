package com.chernov.employeeservice.infrastructure.config;

import com.chernov.employeeservice.api.exception.ApiErrorAuthenticationHandlers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP Basic auth on every /v1/employees/** endpoint; Swagger/OpenAPI docs and the
 * actuator health check stay open so monitoring/API exploration don't need credentials.
 * Credentials come from spring.security.user.name/password (env-configurable), not hardcoded.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ApiErrorAuthenticationHandlers apiErrorAuthenticationHandlers;

    public SecurityConfig(ApiErrorAuthenticationHandlers apiErrorAuthenticationHandlers) {
        this.apiErrorAuthenticationHandlers = apiErrorAuthenticationHandlers;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .antMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/actuator/health/**",
                                "/actuator/info"
                        ).permitAll()
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(apiErrorAuthenticationHandlers))
                .exceptionHandling(handling -> handling
                        .accessDeniedHandler(apiErrorAuthenticationHandlers));
        return http.build();
    }
}
