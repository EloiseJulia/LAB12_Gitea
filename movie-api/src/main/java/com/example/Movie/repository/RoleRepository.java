package com.example.Movie.repository;

import com.example.Movie.model.ERole;
import com.example.Movie.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    
    // Find role by name
    Optional<Role> findByName(ERole name);
    
    // Check if role exists by name
    boolean existsByName(ERole name);
    
    // Find all roles ordered by name
    java.util.List<Role> findAllByOrderByNameAsc();
}