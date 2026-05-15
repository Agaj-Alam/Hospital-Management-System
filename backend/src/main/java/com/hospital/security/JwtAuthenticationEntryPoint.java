package com.hospital.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * ============================================================
 * JWT AUTHENTICATION ENTRY POINT
 * ============================================================
 * 
 * This class handles what happens when an UNAUTHENTICATED user
 * tries to access a PROTECTED endpoint.
 * 
 * WITHOUT this class:
 * Spring would return a default HTML login page (not useful for REST APIs).
 * 
 * WITH this class:
 * We return a clean JSON 401 error response.
 * 
 * WHEN IS THIS CALLED?
 * ────────────────────
 * - When a request has NO token and tries to access a protected URL
 * - When a request has an INVALID/EXPIRED token
 * - Basically whenever authentication fails
 * 
 * The frontend catches this 401 response and redirects to the login page.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    /**
     * Called when authentication fails.
     * 
     * @param request       the request that caused the exception
     * @param response      the response to send back
     * @param authException the exception that was thrown
     */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        // Set response content type to JSON
        response.setContentType("application/json");
        
        // Set HTTP status to 401 Unauthorized
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        // Write a JSON error response body
        response.getWriter().write(
                "{\"status\": 401, " +
                "\"message\": \"Unauthorized\", " +
                "\"details\": \"You need to login to access this resource. " +
                "Please provide a valid JWT token in the Authorization header.\"}"
        );
    }
}
