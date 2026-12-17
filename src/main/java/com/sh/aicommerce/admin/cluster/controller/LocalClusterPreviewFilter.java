package com.sh.aicommerce.admin.cluster.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class LocalClusterPreviewFilter extends OncePerRequestFilter {
    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1");
    private static final Set<String> LOOPBACK = Set.of("127.0.0.1", "::1", "0:0:0:0:0:0:0:1");
    private static final Long PREVIEW_MEMBER_ID = 3L;

    public static boolean localRequest(HttpServletRequest request) {
        return LOOPBACK.contains(request.getRemoteAddr())
                && LOCAL_HOSTS.contains(request.getServerName())
                && request.getHeader("X-Forwarded-For") == null
                && request.getHeader("X-Forwarded-Host") == null
                && request.getHeader("Forwarded") == null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/api/admin/clusters/")
                && localRequest(request)
                && "same-origin".equals(request.getHeader("Sec-Fetch-Site"))
                && "1".equals(request.getHeader("X-Cluster-Preview"))
                && request.getHeader("Authorization") == null) {
            var auth = UsernamePasswordAuthenticationToken.authenticated(PREVIEW_MEMBER_ID, null, List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
}
