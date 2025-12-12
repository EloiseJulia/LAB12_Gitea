package com.movies.movieapi.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String SECRET_KEY;

    @Value("${jwt.expiration}")
    private long EXPIRATION_TIME;

    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public void debugToken(String token) {
        try {
            String username = extractUsername(token);
            Date expirationDate = extractExpiration(token);
            boolean isExpired = isTokenExpired(token);

            System.out.println("===== JWT token debug =====");
            System.out.println("Token: " + token);
            System.out.println("Username: " + username);
            System.out.println("Expires at: " + expirationDate);
            System.out.println("Expired: " + isExpired);
            System.out.println("==========================");
        } catch (ExpiredJwtException e) {
            System.out.println("Token debug failed: expired -> " + e.getMessage());
        } catch (SignatureException e) {
            System.out.println("Token debug failed: bad signature -> " + e.getMessage());
        } catch (MalformedJwtException e) {
            System.out.println("Token debug failed: malformed -> " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Token debug failed: unknown error -> " + e.getMessage());
        }
    }
}
