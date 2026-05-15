package com.hospital.repository;

import com.hospital.entity.User;
import com.hospital.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * USER REPOSITORY
 * ============================================================
 * 
 * Spring Data JPA repository for User entity.
 * JpaRepository<User, Long> provides CRUD methods automatically:
 * - save(), findById(), findAll(), deleteById(), count(), etc.
 * 
 * Custom query methods below use Spring Data's "query derivation" —
 * Spring generates SQL from the method name automatically.
 * Example: findByEmail → SELECT * FROM users WHERE email = ?
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find user by email (used for login authentication) */
    Optional<User> findByEmail(String email);

    /** Check if email is already registered (used during registration) */
    boolean existsByEmail(String email);

    /** Find all users with a specific role (e.g., all patients) */
    List<User> findByRole(Role role);

    /** Count users by role (for dashboard statistics) */
    long countByRole(Role role);

    /** Count active users by role */
    long countByRoleAndActive(Role role, boolean active);
}
