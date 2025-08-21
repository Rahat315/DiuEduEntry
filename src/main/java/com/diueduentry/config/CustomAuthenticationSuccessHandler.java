package com.diueduentry.config; // Make sure this class is in the 'config' package

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component; // This annotation is essential

import java.io.IOException;
import java.util.Collection;

@Component // This tells Spring to create and manage this class as a component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        String redirectUrl = "/home"; // Default to home page

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        for (GrantedAuthority grantedAuthority : authorities) {
            String authorityName = grantedAuthority.getAuthority();

            if (authorityName.equals("ROLE_ADMIN")) {
                redirectUrl = "/admin"; // If admin, set redirect to /admin
                break; // Stop checking once we find the admin role
            }
        }

        // Redirect to the determined URL
        response.sendRedirect(redirectUrl);
    }
}