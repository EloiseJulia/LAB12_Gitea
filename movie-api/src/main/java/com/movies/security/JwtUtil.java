package com.movies.security;

import com.movies.config.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private final JwtProperties jwtProps;

    // 单构造器注入
    public JwtUtil(JwtProperties jwtProps) {
        this.jwtProps = jwtProps;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProps.getSecret().getBytes());
    }

    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                   .subject(userDetails.getUsername())
                   .issuedAt(new Date())
                   .expiration(new Date(System.currentTimeMillis() + jwtProps.getExpiration()))
                   .signWith(getSigningKey())
                   .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean validate(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                   .verifyWith(getSigningKey())
                   .build()
                   .parseSignedClaims(token)
                   .getPayload();
    }
}