package com.sh.aicommerce.admin.admin.service;

import com.sh.aicommerce.admin.admin.dto.AdminLoginRequestDto;
import com.sh.aicommerce.admin.admin.dto.AdminLoginResponseDto;
import com.sh.aicommerce.admin.admin.repository.AdminRepository;
import com.sh.aicommerce.common.exception.auth.AuthException;
import com.sh.aicommerce.entity.Admin;
import com.sh.aicommerce.enums.admin.AdminStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    private final AuthenticationManager adminAuthenticationManager;
    private final SessionAuthenticationStrategy sessionStrategy;
    private final HttpSessionSecurityContextRepository contexts = new HttpSessionSecurityContextRepository();
    private final SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

    public AdminService(AdminRepository adminRepository,
                        PasswordEncoder encoder, HttpSessionCsrfTokenRepository csrfTokens) {
        this.adminRepository = adminRepository;
        var provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(this::loadAdmin);
        provider.setPasswordEncoder(encoder);
        this.adminAuthenticationManager = new ProviderManager(provider);
        this.sessionStrategy = new CompositeSessionAuthenticationStrategy(List.of(
                new ChangeSessionIdAuthenticationStrategy(), new CsrfAuthenticationStrategy(csrfTokens)));
    }

    public AdminLoginResponseDto login(AdminLoginRequestDto dto, HttpServletRequest request,
                                       HttpServletResponse response) {
        var authentication = adminAuthenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dto.getEmail(), dto.getPwd()));
        sessionStrategy.onAuthentication(authentication, request, response);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        return AdminLoginResponseDto.from((AdminPrincipal) authentication.getPrincipal());
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        logoutHandler.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
    }

    public Admin requireActiveAdmin(Long adminId) {
        return adminRepository.findByIdAndStatus(adminId, AdminStatus.ACTIVE)
                .orElseThrow(() -> new AuthException("활성 관리자 계정을 찾을 수 없습니다."));
    }

    public boolean isActive(AdminPrincipal principal) {
        return principal.getId() != null && adminRepository.existsByIdAndEmailAndStatus(
                principal.getId(), principal.getUsername(), AdminStatus.ACTIVE);
    }

    private UserDetails loadAdmin(String email) {
        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("관리자 계정을 찾을 수 없습니다."));

        return new AdminPrincipal(admin);
    }
}
