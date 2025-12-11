package com.example.Movie.security;

import com.example.Security.UserDetailsImpl;
import com.example.Movie.dto.JwtResponse;
import com.example.Movie.dto.LoginRequest;
import com.example.Movie.dto.SignupRequest;
import com.example.Movie.model.ERole;
import com.example.Movie.model.Role;
import com.example.Movie.model.User;
import com.example.Movie.repository.RoleRepository;
import com.example.Movie.repository.UserRepository;
import com.example.Security.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private com.example.Movie.service.AuthService authService;

    private User testUser;
    private Role userRole;
    private Role adminRole;
    private LoginRequest loginRequest;
    private SignupRequest signupRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setEnabled(true);
        testUser.setLastLogin(LocalDateTime.now().minusDays(1));

        userRole = new Role();
        userRole.setId(1);
        userRole.setName(ERole.ROLE_USER);
        userRole.setDescription("Regular user");

        adminRole = new Role();
        adminRole.setId(2);
        adminRole.setName(ERole.ROLE_ADMIN);
        adminRole.setDescription("Administrator");

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        signupRequest = new SignupRequest();
        signupRequest.setUsername("newuser");
        signupRequest.setEmail("newuser@example.com");
        signupRequest.setPassword("password123");
        signupRequest.setRoles(Collections.singleton("user"));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    /* ----------------------------- 测试方法 ----------------------------- */

    @Test
    void testAuthenticateUser_Success() {
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        UserDetailsImpl userDetails = new UserDetailsImpl(1L, "testuser", "test@example.com", "encodedPassword",
                authorities);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtTokenUtil.generateToken(authentication)).thenReturn("jwtToken");

        JwtResponse response = authService.authenticateUser(loginRequest);

        assertNotNull(response);
        assertEquals("jwtToken", response.getToken());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void testUpdatePassword_Success() {
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";

        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(testUser));
        // 关键修复：第二个参数必须是用户当前密码哈希值 "encodedPassword"
        when(passwordEncoder.matches(eq("oldPassword"), eq("encodedPassword"))).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        var response = authService.updatePassword(oldPassword, newPassword);

        assertNotNull(response);
        assertEquals("Password updated successfully!", response.getMessage());
        verify(passwordEncoder).matches(eq("oldPassword"), eq("encodedPassword"));
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void testRegisterUser_Success_WithDefaultRole() {
        signupRequest.setRoles(null);

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(ERole.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        var response = authService.registerUser(signupRequest);

        assertNotNull(response);
        assertEquals("User registered successfully!", response.getMessage());

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(roleRepository).findByName(ERole.ROLE_USER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_Success_WithAdminRole() {
        signupRequest.setRoles(Collections.singleton("admin"));

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.of(adminRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        var response = authService.registerUser(signupRequest);

        assertNotNull(response);
        assertEquals("User registered successfully!", response.getMessage());

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(roleRepository).findByName(ERole.ROLE_ADMIN);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_UsernameAlreadyTaken() {
        when(userRepository.existsByUsername("newuser")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.registerUser(signupRequest));

        assertEquals("Error: Username is already taken!", exception.getMessage());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_EmailAlreadyInUse() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.registerUser(signupRequest));

        assertEquals("Error: Email is already in use!", exception.getMessage());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_RoleNotFound() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(ERole.ROLE_USER)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.registerUser(signupRequest));

        assertEquals("Error: Role is not found.", exception.getMessage());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(roleRepository).findByName(ERole.ROLE_USER);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testGetCurrentUserInfo_Success() {
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        testUser.setRoles(roles);
        testUser.setCreatedAt(LocalDateTime.now().minusDays(30));
        testUser.setLastLogin(LocalDateTime.now().minusHours(1));

        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(testUser));

        var response = authService.getCurrentUserInfo();

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        assertEquals(1, response.getRoles().size());
        assertEquals("ROLE_USER", response.getRoles().get(0));
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getLastLogin());
        assertTrue(response.getEnabled());

        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("testuser");
    }

    @Test
    void testGetCurrentUserInfo_UserNotFound() {
        when(authentication.getName()).thenReturn("nonexistent");
        when(userRepository.findByUsernameAndDeletedFalse("nonexistent")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.getCurrentUserInfo());

        assertEquals("User not found", exception.getMessage());
        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("nonexistent");
    }

    @Test
    void testUpdatePassword_UserNotFound() {
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";

        when(authentication.getName()).thenReturn("nonexistent");
        when(userRepository.findByUsernameAndDeletedFalse("nonexistent")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.updatePassword(oldPassword, newPassword));

        assertEquals("User not found", exception.getMessage());
        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("nonexistent");
        verify(passwordEncoder, never()).matches(any(), any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testUpdatePassword_OldPasswordIncorrect() {
        String oldPassword = "wrongPassword";
        String newPassword = "newPassword";

        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, testUser.getPassword())).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.updatePassword(oldPassword, newPassword));

        assertEquals("Old password is incorrect", exception.getMessage());
        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("testuser");
        verify(passwordEncoder).matches(oldPassword, testUser.getPassword());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testDeactivateAccount_Success() {
        testUser.setEnabled(true);
        testUser.setDeleted(false);

        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        var response = authService.deactivateAccount();

        assertNotNull(response);
        assertEquals("Account deactivated successfully!", response.getMessage());
        assertFalse(testUser.getEnabled());
        assertTrue(testUser.getDeleted());
        assertNotNull(testUser.getDeletedAt());

        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("testuser");
        verify(userRepository).save(testUser);
    }

    @Test
    void testDeactivateAccount_UserNotFound() {
        when(authentication.getName()).thenReturn("nonexistent");
        when(userRepository.findByUsernameAndDeletedFalse("nonexistent")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.deactivateAccount());

        assertEquals("User not found", exception.getMessage());
        verify(authentication).getName();
        verify(userRepository).findByUsernameAndDeletedFalse("nonexistent");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_MultipleRoles() {
        signupRequest.setRoles(new HashSet<>(Arrays.asList("admin", "moderator")));

        Role moderatorRole = new Role();
        moderatorRole.setId(3);
        moderatorRole.setName(ERole.ROLE_MODERATOR);
        moderatorRole.setDescription("Moderator");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName(ERole.ROLE_MODERATOR)).thenReturn(Optional.of(moderatorRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        var response = authService.registerUser(signupRequest);

        assertNotNull(response);
        assertEquals("User registered successfully!", response.getMessage());

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(roleRepository).findByName(ERole.ROLE_ADMIN);
        verify(roleRepository).findByName(ERole.ROLE_MODERATOR);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_InvalidRoleFallsBackToUserRole() {
        signupRequest.setRoles(Collections.singleton("invalidrole"));

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(ERole.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        var response = authService.registerUser(signupRequest);

        assertNotNull(response);
        assertEquals("User registered successfully!", response.getMessage());

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(roleRepository).findByName(ERole.ROLE_USER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testAuthenticateUser_MultipleRoles() {
        List<GrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN"));

        UserDetailsImpl userDetails = new UserDetailsImpl(
                1L, "testuser", "test@example.com", "encodedPassword", authorities);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtTokenUtil.generateToken(authentication)).thenReturn("jwtToken");

        JwtResponse response = authService.authenticateUser(loginRequest);

        assertNotNull(response);
        assertEquals(2, response.getRoles().size());
        assertTrue(response.getRoles().contains("ROLE_USER"));
        assertTrue(response.getRoles().contains("ROLE_ADMIN"));
    }
}