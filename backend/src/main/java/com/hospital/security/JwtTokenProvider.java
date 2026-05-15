package com.hospital.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * ============================================================
 * JWT TOKEN PROVIDER - Heart of JWT Authentication
 * ============================================================
 * 
 * This class handles all JWT token operations:
 * 1. GENERATING tokens after successful login
 * 2. VALIDATING tokens on every request
 * 3. EXTRACTING user information from tokens
 * 
 * HOW JWT WORKS (step by step):
 * ─────────────────────────────
 * 
 * 1. User logs in with email + password
 * 2. Server validates credentials against database
 * 3. If valid, server creates a JWT token containing:
 *    - Subject: user's email (who this token belongs to)
 *    - IssuedAt: current timestamp
 *    - Expiration: current time + 24 hours
 *    - Signature: HMAC-SHA256 hash using our secret key
 * 
 * 4. Token structure (3 parts separated by dots):
 *    HEADER.PAYLOAD.SIGNATURE
 *    
 *    Header:  {"alg": "HS256", "typ": "JWT"}
 *    Payload: {"sub": "user@email.com", "iat": 1234567890, "exp": 1234654290}
 *    Signature: HMACSHA256(base64(header) + "." + base64(payload), secretKey)
 * 
 * 5. Token is sent to frontend in the login response
 * 6. Frontend stores it in localStorage
 * 7. On every API request, frontend sends: Authorization: Bearer <token>
 * 8. Server's JwtAuthenticationFilter intercepts the request
 * 9. This class validates the token's signature and expiration
 * 10. If valid, the user is authenticated for this request
 * 
 * SECURITY NOTES:
 * ──────────────
 * - The secret key must be kept SECRET. If someone gets it,
 *   they can forge tokens and impersonate any user.
 * - Tokens are stateless — server doesn't store them.
 *   This means you can't "invalidate" a token server-side
 *   (without a blacklist). It expires naturally.
 * - Use HTTPS in production to prevent token interception.
 */
@Component
public class JwtTokenProvider {

    /**
     * Secret key loaded from application.properties.
     * @Value injects the property value at startup.
     * This key is used to SIGN and VERIFY tokens.
     */
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /**
     * Token expiration time in milliseconds.
     * Default: 86400000ms = 24 hours.
     * After this time, the token becomes invalid and
     * the user must log in again.
     */
    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Creates the signing key from our secret string.
     * 
     * Why Base64 decode? Our secret in application.properties is
     * Base64-encoded for safe storage. We decode it here to get
     * the raw bytes needed for HMAC-SHA256 signing.
     * 
     * @return SecretKey object for JWT signing
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * GENERATES a new JWT token after successful authentication.
     * 
     * Called by AuthService after login credentials are verified.
     * 
     * @param authentication Spring Security Authentication object
     *                       containing the authenticated user's details
     * @return Signed JWT token string
     * 
     * FLOW:
     * 1. Extract the username (email) from the Authentication object
     * 2. Set the current time as "issued at"
     * 3. Calculate expiration (now + 24 hours)
     * 4. Build the JWT with subject, dates, and signature
     * 5. Return the compact (encoded) token string
     */
    public String generateToken(Authentication authentication) {
        // Get the email of the authenticated user
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String email = userDetails.getUsername();

        // Current timestamp
        Date now = new Date();
        
        // Expiration = now + configured expiration time
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        // Build and sign the JWT token
        return Jwts.builder()
                .subject(email)              // WHO this token is for
                .issuedAt(now)               // WHEN it was created
                .expiration(expiryDate)      // WHEN it expires
                .signWith(getSigningKey())   // SIGN with our secret key
                .compact();                  // Convert to string
    }

    /**
     * Overloaded method to generate token directly from email.
     * Useful when we need to create a token without an Authentication object.
     */
    public String generateTokenFromEmail(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * EXTRACTS the username (email) from a JWT token.
     * 
     * Called by JwtAuthenticationFilter to identify who is
     * making the request.
     * 
     * HOW IT WORKS:
     * 1. Parse the token using our secret key
     * 2. Verify the signature (ensures token wasn't tampered with)
     * 3. Extract the "subject" claim (which is the email)
     * 
     * @param token JWT token string
     * @return User's email address
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())    // Use our key to verify
                .build()
                .parseSignedClaims(token)       // Parse and verify signature
                .getPayload();                  // Get the payload (claims)

        return claims.getSubject();             // Return the email
    }

    /**
     * VALIDATES a JWT token.
     * 
     * Called on EVERY incoming request by JwtAuthenticationFilter.
     * Checks:
     * 1. Is the signature valid? (token wasn't tampered with)
     * 2. Has the token expired?
     * 3. Is the token properly formatted?
     * 
     * @param token JWT token string to validate
     * @return true if token is valid, false otherwise
     * 
     * POSSIBLE FAILURES:
     * - ExpiredJwtException: token has expired (user must re-login)
     * - MalformedJwtException: token format is wrong
     * - SignatureException: token was tampered with
     * - UnsupportedJwtException: token uses unsupported algorithm
     * - IllegalArgumentException: token string is empty/null
     */
    public boolean validateToken(String token) {
        try {
            // Attempt to parse and verify the token
            // If any check fails, an exception is thrown
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            
            return true; // Token is valid!
        } catch (SecurityException e) {
            // Invalid JWT signature — someone tampered with the token
            System.err.println("Invalid JWT signature: " + e.getMessage());
        } catch (MalformedJwtException e) {
            // Token format is wrong (not a valid JWT)
            System.err.println("Invalid JWT token: " + e.getMessage());
        } catch (ExpiredJwtException e) {
            // Token has expired — user needs to log in again
            System.err.println("JWT token is expired: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            // Token uses an algorithm we don't support
            System.err.println("JWT token is unsupported: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // Token string is empty or null
            System.err.println("JWT claims string is empty: " + e.getMessage());
        }
        
        return false; // Token is invalid
    }
}
