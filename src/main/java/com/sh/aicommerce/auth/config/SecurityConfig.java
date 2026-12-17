package com.sh.aicommerce.auth.config;

import com.sh.aicommerce.auth.jwt.JwtFilter;
import com.sh.aicommerce.admin.cluster.controller.LocalClusterPreviewFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/api/admin/clusters/**").authenticated()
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
                                // 나중에 관리자만 접근 할 수 있도록 수정
                                "/api/admin/product",
                                "/api/admin/inBound",// 나중에 관리자만 접근할 수 있도록 수정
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
