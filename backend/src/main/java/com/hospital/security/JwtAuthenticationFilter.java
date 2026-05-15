package com.hospital.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * ============================================================
 * JWT AUTHENTICATION FILTER
 * ============================================================
 * 
 * This filter runs BEFORE every HTTP request reaches our controllers.
 * It checks if the request has a valid JWT token and, if so,
 * authenticates the user for the duration of that request.
 * 
 * FILTER CHAIN FLOW:
 * ──────────────────
 * 
 * HTTP Request
 *     │
 *     ▼
 * ┌─────────────────────────────┐
 * │  JwtAuthenticationFilter    │  ◄── THIS CLASS
 * │  1. Extract token from      │
 * │     Authorization header    │
 * │  2. Validate token          │
 * │  3. Load user from DB       │
 * │  4. Set SecurityContext     │
 * └────────────┬────────────────┘
 *              │
 *              ▼
 * ┌─────────────────────────────┐
 * │  Other Security Filters     │
 * │  (CORS, CSRF, etc.)        │
 * └────────────┬────────────────┘
 *              │
 *              ▼
 * ┌─────────────────────────────┐
 * │  Controller                 │  ◄── Your REST endpoint
 * │  (only reached if auth OK)  │
 * └─────────────────────────────┘
 * 
 * WHY OncePerRequestFilter?
 * ─────────────────────────
 * Ensures this filter runs exactly ONCE per request.
 * Some servlet containers might call filters multiple times
 * during internal forwards/includes. This prevents that.
 * 
 * IMPORTANT: This filter does NOT block requests.
 * If no token is found, it simply doesn't set authentication
 * and lets the security chain decide (some endpoints are public).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    /**
     * Core filter method — runs for every HTTP request.
     * 
     * STEP-BY-STEP:
     * 1. Extract the JWT token from the "Authorization" header
     * 2. If token exists and is valid:
     *    a. Extract the email from the token
     *    b. Load the full user details from database
     *    c. Create an Authentication object
     *    d. Set it in the SecurityContext (marks user as "authenticated")
     * 3. Continue the filter chain (pass to next filter/controller)
     * 
     * @param request  incoming HTTP request
     * @param response HTTP response (not used here)
     * @param filterChain the chain of filters to continue
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            // STEP 1: Get the JWT token from the request header
            String jwt = getJwtFromRequest(request);

            // STEP 2: Validate the token
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {

                // STEP 3: Extract the email from the token
                String email = tokenProvider.getUsernameFromToken(jwt);

                // STEP 4: Load user details from database
                // This fetches the user and their roles/authorities
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                // STEP 5: Create an Authentication object
                // UsernamePasswordAuthenticationToken is Spring's way of
                // representing an authenticated user
                // Parameters: principal (user), credentials (null since we have token), authorities
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,   // WHO is authenticated
                                null,          // No password needed (we have JWT)
                                userDetails.getAuthorities()  // WHAT they can do (roles)
                        );

                // Add request details (IP address, session, etc.)
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // STEP 6: Set authentication in SecurityContext
                // After this line, Spring Security knows the user is authenticated
                // Controllers can access this via @AuthenticationPrincipal or
                // SecurityContextHolder.getContext().getAuthentication()
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            // If anything goes wrong, don't authenticate the user
            // The request will continue as "anonymous"
            System.err.println("Could not set user authentication: " + e.getMessage());
        }

        // STEP 7: Continue the filter chain
        // This passes the request to the next filter or controller
        // ALWAYS call this — even if authentication failed!
        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the JWT token from the HTTP request's Authorization header.
     * 
     * Expected format: "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
     * 
     * We strip "Bearer " (7 characters) to get just the token.
     * 
     * @param request HTTP request
     * @return JWT token string, or null if not present
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // Get the Authorization header value
        String bearerToken = request.getHeader("Authorization");

        // Check if it exists and starts with "Bearer "
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // Return everything after "Bearer " (index 7 onwards)
            return bearerToken.substring(7);
        }

        return null; // No token found
    }
}
