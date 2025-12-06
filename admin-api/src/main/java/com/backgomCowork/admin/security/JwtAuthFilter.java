package com.backgomCowork.admin.security;

import com.backgomCowork.admin.repo.AdminUserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final AdminUserRepository adminRepo;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        var p = request.getRequestURI();
        return p.startsWith("/api/admin/auth/") || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        var auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            var token = auth.substring(7);
            try {
                var claims = jwtService.parseAccess(token);
                var adminId = UUID.fromString(claims.getSubject());
                var admin = adminRepo.findById(adminId).filter(a -> a.isEnabled()).orElse(null);
                if (admin != null) {
                    var principal = new AdminPrincipal(admin.getId(), admin.getEmail());
                    var authentication = new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                    );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (JwtException | IllegalArgumentException ignored) {
                // invalid token -> let SecurityEntryPoint handle
            }
        }

        chain.doFilter(request, response);
    }
}
