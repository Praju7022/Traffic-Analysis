package com.traffic.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Role-based redirect on successful login. All roles land on the dashboard,
 * which itself renders role-aware widgets, but the redirect target is kept
 * here so it is easy to diverge per role later.
 */
@Component
public class RoleRedirectSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        String target = "/dashboard";
        if (roles.contains("ROLE_ADMIN")) {
            target = "/dashboard";
        } else if (roles.contains("ROLE_TRAFFIC_POLICE")) {
            target = "/dashboard";
        } else if (roles.contains("ROLE_USER")) {
            target = "/dashboard";
        }
        response.sendRedirect(request.getContextPath() + target);
    }
}
