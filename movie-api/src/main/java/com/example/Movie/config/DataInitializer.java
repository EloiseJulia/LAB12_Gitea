package com.example.Movie.config;
import org.springframework.context.annotation.Profile;
import com.example.Movie.model.ERole;
import com.example.Movie.model.Role;
import com.example.Movie.model.User;
import com.example.Movie.repository.RoleRepository;
import com.example.Movie.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.HashSet;
import java.util.Set;

@Component
@Profile({"!test", "!docker"})   // 测试 & CI docker 阶段都不初始化
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, 
                          UserRepository userRepository, 
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Initialize roles
        initializeRoles();
        
        // Initialize admin user
        initializeAdminUser();
    }

    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role userRole = new Role(ERole.ROLE_USER, "Regular user role");
            Role adminRole = new Role(ERole.ROLE_ADMIN, "Administrator role");
            Role moderatorRole = new Role(ERole.ROLE_MODERATOR, "Moderator role");
            
            roleRepository.save(userRole);
            roleRepository.save(adminRole);
            roleRepository.save(moderatorRole);
            
            System.out.println("Roles initialized successfully");
        }
    }

    private void initializeAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@movieapi.com");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setEnabled(true);
            
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Error: Admin role not found."));
            roles.add(adminRole);
            
            admin.setRoles(roles);
            userRepository.save(admin);
            
            System.out.println("Admin user created: admin / Admin123!");
        }
    }
}