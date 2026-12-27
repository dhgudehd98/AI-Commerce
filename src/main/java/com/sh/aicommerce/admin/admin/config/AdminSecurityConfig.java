package com.sh.aicommerce.admin.admin.config;

import com.sh.aicommerce.admin.admin.service.AdminService;
import com.sh.aicommerce.admin.admin.service.AdminPrincipal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorityAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

@Configuration
public class AdminSecurityConfig {

    @Bean
    public HttpSessionCsrfTokenRepository adminCsrfTokens() {
        return new HttpSessionCsrfTokenRepository();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http, AdminService adminService,
                                                HttpSessionCsrfTokenRepository csrfTokens) throws Exception {
        var adminRole = AuthorityAuthorizationManager.<RequestAuthorizationContext>hasRole("ADMIN");

        return http.securityMatcher("/admin/**", "/api/admin/**")
                .csrf(csrf -> csrf.csrfTokenRepository(csrfTokens))
                .requestCache(cache -> cache.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/admin/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/login", "/api/admin/logout").permitAll()
                        .anyRequest().access((authentication, context) -> {
                            if (!adminRole.check(authentication, context).isGranted()) {
                                return new AuthorizationDecision(false);
                            }
                            boolean active = authentication.get().getPrincipal() instanceof AdminPrincipal principal
                                    && adminService.isActive(principal);
                            if (!active) {
                                var session = context.getRequest().getSession(false);
                                if (session != null) {
                                    session.invalidate();
                                }
                            }
                            return new AuthorizationDecision(active);
                        }))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(logout -> logout.disable())
                .build();
    }
}
