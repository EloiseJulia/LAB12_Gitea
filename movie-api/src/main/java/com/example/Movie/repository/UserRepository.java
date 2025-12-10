package com.example.Movie.repository;

import com.example.Movie.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Find user by username
    Optional<User> findByUsername(String username);
    
    // Find user by email
    Optional<User> findByEmail(String email);
    
    // Find user by username and not deleted
    Optional<User> findByUsernameAndDeletedFalse(String username);
    
    // Find user by email and not deleted
    Optional<User> findByEmailAndDeletedFalse(String email);
    
    // Find user by ID and not deleted - 添加这个方法
    Optional<User> findByIdAndDeletedFalse(Long id);
    
    // Check if username exists
    boolean existsByUsername(String username);
    
    // Check if email exists
    boolean existsByEmail(String email);
    
    // Check if username exists and not deleted
    boolean existsByUsernameAndDeletedFalse(String username);
    
    // Check if email exists and not deleted
    boolean existsByEmailAndDeletedFalse(String email);
    
    // Find all non-deleted users
    List<User> findByDeletedFalse();
    
    // Find users by role
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName AND u.deleted = false")
    List<User> findByRoleName(@Param("roleName") String roleName);
    
    // Find users created after a date
    List<User> findByCreatedAtAfter(LocalDateTime date);
    
    // Find users with last login before a date (inactive users)
    List<User> findByLastLoginBefore(LocalDateTime date);
    
    // Find enabled users
    List<User> findByEnabledTrueAndDeletedFalse();
    
    // Find disabled users
    List<User> findByEnabledFalseAndDeletedFalse();
    
    // Count users by registration month
    @Query("SELECT FUNCTION('MONTH', u.createdAt), FUNCTION('YEAR', u.createdAt), COUNT(u) " +
           "FROM User u WHERE u.deleted = false " +
           "GROUP BY FUNCTION('MONTH', u.createdAt), FUNCTION('YEAR', u.createdAt) " +
           "ORDER BY FUNCTION('YEAR', u.createdAt) DESC, FUNCTION('MONTH', u.createdAt) DESC")
    List<Object[]> countUsersByMonth();
    
    // Search users by username or email
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "u.deleted = false")
    List<User> searchUsers(@Param("search") String search);
}