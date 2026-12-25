package com.sh.aicommerce.auth.config;

import com.sh.aicommerce.auth.jwt.JwtFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // JWT 필터는 회원 SecurityFilterChain 안에서만 실행한다.
    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration() {
        var registration = new FilterRegistrationBean<>(jwtFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    @Order(2)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(HttpMethod.PUT, "/api/product/*/wishlist").authenticated()
//                        .requestMatchers(HttpMethod.DELETE, "/api/product/*/wishlist").authenticated()
//                        .requestMatchers("/api/members/me/wishlist").authenticated()
                        .requestMatchers(
                                "/",
                                "order/complete/*",
                                "/css/admin-layout.css",
                                "/api/**",
                                "/api/auth/login",
                                "/api/auth/join",
                                "/api/auth/refresh",
                                "/api/search/autoCompletion",
                                "/api/search/**",
                                "/api/product",
                                "/api/order/**",
                                "/api/pay/**",
                                "api/**",
                                "/mypage/**",

                                "/api/toss/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);


        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }
}
