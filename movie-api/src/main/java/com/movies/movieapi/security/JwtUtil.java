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

    // 为用户生成 JWT 令牌
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 从令牌中提取用户名
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 验证令牌是否对应用户
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // 检查令牌是否已过期
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 从令牌中提取过期日期
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // 从令牌中提取特定的声明
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 从令牌中提取所有声明
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 获取 JWT 的签名密钥
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // ========== 新增调试方法 ==========
    public void debugToken(String token) {
        try {
            // 提取令牌核心信息
            String username = extractUsername(token);
            Date expirationDate = extractExpiration(token);
            boolean isExpired = isTokenExpired(token);
            
            // 打印调试日志（控制台可见）
            System.out.println("===== JWT 令牌调试信息 =====");
            System.out.println("令牌内容：" + token);
            System.out.println("提取的用户名：" + username);
            System.out.println("令牌过期时间：" + expirationDate);
            System.out.println("令牌是否已过期：" + isExpired);
            System.out.println("============================");
        } catch (ExpiredJwtException e) {
            System.out.println("令牌调试失败：令牌已过期 → " + e.getMessage());
        } catch (SignatureException e) {
            System.out.println("令牌调试失败：签名无效 → " + e.getMessage());
        } catch (MalformedJwtException e) {
            System.out.println("令牌调试失败：格式错误 → " + e.getMessage());
        } catch (Exception e) {
            System.out.println("令牌调试失败：未知错误 → " + e.getMessage());
        }
    }
}