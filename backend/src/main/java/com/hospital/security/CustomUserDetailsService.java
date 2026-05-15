package com.hospital.security;

import com.hospital.entity.User;
import com.hospital.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;

/**
 * ============================================================
 * CUSTOM USER DETAILS SERVICE
 * ============================================================
 * 
 * This class is the BRIDGE between our User entity and
 * Spring Security's authentication system.
 * 
 * Spring Security doesn't know about our User entity directly.
 * It works with its own UserDetails interface.
 * This service loads our User from the database and converts
 * it into a format Spring Security understands.
 * 
 * WHEN IS THIS CALLED?
 * ────────────────────
 * 1. During LOGIN: AuthenticationManager calls this to load the user
 *    and compare the provided password with the stored hash.
 * 
 * 2. During JWT FILTER: JwtAuthenticationFilter calls this to load
 *    the user after extracting their email from the JWT token.
 * 
 * WHY UserDetailsService?
 * ──────────────────────
 * Spring Security is designed to be database-agnostic.
 * By implementing UserDetailsService, we tell Spring Security
 * HOW to load users from OUR specific database.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Loads a user by their email (which serves as the "username").
     * 
     * Spring Security calls this method during authentication.
     * 
     * @param email the email to look up
     * @return UserDetails object containing user info and authorities
     * @throws UsernameNotFoundException if no user found with this email
     * 
     * FLOW:
     * 1. Look up user in database by email
     * 2. If not found, throw exception (login fails)
     * 3. If found, convert our User entity to Spring's UserDetails:
     *    - email -> username
     *    - password hash -> password
     *    - role -> granted authority
     *    - active status -> account enabled/disabled
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Step 1: Find user in our database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email
                ));

        // Step 2: Convert our Role enum to Spring Security's GrantedAuthority
        // Spring Security uses GrantedAuthority to check permissions
        // Our role "ROLE_ADMIN" becomes a GrantedAuthority that Spring can check
        Collection<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(user.getRole().name())
        );

        // Step 3: Return Spring Security's User object
        // This is NOT our User entity — it's Spring's built-in User class
        // Parameters: username, password, enabled, accountNonExpired,
        //             credentialsNonExpired, accountNonLocked, authorities
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),        // Username (we use email)
                user.getPassword(),     // BCrypt hashed password
                user.isActive(),        // Is account active?
                true,                   // Account not expired
                true,                   // Credentials not expired
                true,                   // Account not locked
                authorities             // User's roles/permissions
        );
    }
}
