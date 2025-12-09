package com.movies.service;

import com.movies.dto.LoginRequest;
import com.movies.model.User;
import com.movies.repository.UserRepository;
import com.movies.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    @Lazy // ✅ 延迟注入，打破循环
    private AuthenticationConfiguration authenticationConfiguration;

    private AuthenticationManager authenticationManager;

    // ✅ 延迟初始化：第一次使用时才获取
    private AuthenticationManager getAuthenticationManager() throws Exception {
        if (this.authenticationManager == null) {
            this.authenticationManager = authenticationConfiguration.getAuthenticationManager();
        }
        return this.authenticationManager;
    }

    public void register(LoginRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        User user = new User(req.getUsername(), passwordEncoder.encode(req.getPassword()));
        userRepository.save(user);
    }

    public String login(LoginRequest req) throws Exception {
        getAuthenticationManager().authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        return jwtUtil.generateToken(loadUserByUsername(req.getUsername()));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}