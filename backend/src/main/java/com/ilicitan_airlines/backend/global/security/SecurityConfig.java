package com.ilicitan_airlines.backend.global.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .cors(_ -> {})
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository())
                        .requireCsrfProtectionMatcher(this::requiresCsrfProtection)
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/actuator/health"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/auth/csrf",
                                "/flights/status"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/payments/stripe/webhook",
                                "/payments/checkout",
                                "/auth/email-verification/request",
                                "/auth/password-reset/request",
                                "/auth/password-reset/confirm",
                                "/auth/google/challenge",
                                "/auth/google/login",
                                "/auth/google/link",
                                "/auth/register",
                                "/auth/login",
                                "/auth/refresh",
                                "/auth/logout",
                                "/flights/search",
                                "/flights/search/global",
                                "/reservations",
                                "/reservations/access",
                                "/reservations/*/cancel",
                                "/reservations/*/flights/*/checkin"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/reservations").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/payments/*/status",
                                "/payments/return",
                                "/airports/departures",
                                "/airports/departures/*",
                                "/baggage-options",
                                "/flight-seats/*",
                                "/reservations/*",
                                "/reservations/*/flights",
                                "/reservations/*/flights/*",
                                "/reservations/*/flights/*/checkin",
                                "/reservations/*/flights/*/boarding-passes",
                                "/reservations/*/tickets/*/api-data"
                        ).permitAll()
                        .requestMatchers(HttpMethod.PUT, "/reservations/*/tickets/*/api-data").permitAll()
                        .requestMatchers(
                                "/admin/boarding-passes/scan",
                                "/admin/aircrafts/**",
                                "/admin/aircraft-models/**",
                                "/admin/airports/**",
                                "/admin/cities/**",
                                "/admin/countries/**",
                                "/admin/flights/**",
                                "/admin/flight-fares/**",
                                "/admin/flight-seats/**",
                                "/admin/seats/**",
                                "/admin/cabin-classes/**"
                        ).hasAnyRole("SUPER_ADMIN", "FLIGHT_ADMIN")
                        .requestMatchers(
                                "/admin/user-accounts/**",
                                "/admin/reservations/**",
                                "/admin/reservation-flights/**",
                                "/admin/reservation-passengers/**"
                        ).hasAnyRole("SUPER_ADMIN", "USER_ADMIN")
                        .requestMatchers("/admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/user-accounts/me").authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/auth/password/change",
                                "/auth/password/set"
                        ).authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/user-accounts/me/passengers",
                                "/user-accounts/me/passengers/*",
                                "/user-accounts/me/passengers/*/documents",
                                "/user-accounts/me/passengers/*/documents/*"
                        ).authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/user-accounts/me/passengers",
                                "/user-accounts/me/passengers/*/documents"
                        ).authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/user-accounts/me/passengers/*",
                                "/user-accounts/me/passengers/*/documents/*"
                        ).authenticated()
                        .requestMatchers(HttpMethod.DELETE,
                                "/user-accounts/me/passengers/*",
                                "/user-accounts/me/passengers/*/documents/*"
                        ).authenticated()
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    private CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = new CookieCsrfTokenRepository();
        repository.setCookieName("__Host-csrf-token");
        repository.setHeaderName("X-CSRF-TOKEN");
        repository.setCookieCustomizer(cookie -> cookie
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
        );
        return repository;
    }

    private boolean requiresCsrfProtection(HttpServletRequest request) {
        return CsrfFilter.DEFAULT_CSRF_MATCHER.matches(request) && request.getServletPath().startsWith("/auth/")
                && (request.getHeader(HttpHeaders.ORIGIN) != null || request.getHeader("Sec-Fetch-Site") != null
                || (request.getCookies() != null && Arrays.stream(request.getCookies())
                .anyMatch(cookie -> "__Host-refresh-token".equals(cookie.getName())))
        );
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("https://ilicitan-airlines.com", "https://api.ilicitan-airlines.com"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-CSRF-TOKEN", "X-Checkout-Token", "X-Reservation-Token"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}