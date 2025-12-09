package com.movies.movieapi.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import jakarta.annotation.Nonnull;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@Nonnull HttpServletRequest request,
            @Nonnull HttpServletResponse response,
            @Nonnull FilterChain filterChain) throws ServletException, IOException {

        // ========== 新增：强制打印请求信息（验证过滤器是否执行） ==========
        System.out.println("===== JwtAuthenticationFilter 执行 =====");
        System.out.println("请求URI:" + request.getRequestURI());
        System.out.println("请求方法:" + request.getMethod());
        System.out.println("Authorization头:" + request.getHeader("Authorization"));
        System.out.println("======================================");

        // ========== 兼容上下文路径的放行逻辑 ==========
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = requestUri.startsWith(contextPath)
                ? requestUri.substring(contextPath.length())
                : requestUri;

        // 放行 /api/auth/** 接口（注册、登录）
        if (path.startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 步骤 1: 获取 Authorization 请求头
            final String authHeader = request.getHeader("Authorization");

            // 步骤 2: 无令牌或非 Bearer 格式 → 返回 401
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未提供有效令牌");
                return;
            }

            // 步骤 3: 提取 JWT 令牌（去除 "Bearer " 前缀）
            final String jwt = authHeader.substring(7);
            final String username = jwtUtil.extractUsername(jwt);

            // 步骤 4: 验证令牌并认证用户（核心修复逻辑）
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 加载用户信息（失败会抛出 UsernameNotFoundException）
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 验证令牌（包含用户名匹配 + 未过期检查）
                if (jwtUtil.validateToken(jwt, userDetails)) {
                    // 创建认证令牌并设置到 SecurityContext（关键：确保认证信息被正确存储）
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());
                    // 设置请求详情（IP、Session 等）
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // 核心：将认证信息存入上下文
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // 调试日志（可选，用于验证认证信息是否设置成功）
                    System.out.println("===== JWT 认证成功 =====");
                    System.out.println("认证用户：" + username);
                    System.out.println("用户角色：" + userDetails.getAuthorities());
                    System.out.println("=======================");
                } else {
                    // 令牌无效（签名错误/已过期）→ 返回 401
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "令牌无效或已过期");
                    return;
                }
            }

            // 步骤 5: 继续执行过滤器链（认证成功后，后续接口可识别用户）
            filterChain.doFilter(request, response);

        } catch (JwtException e) {
            // 捕获 JWT 相关异常（过期、格式错误、签名错误等）
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "令牌已过期或无效：" + e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常（如用户不存在、加载用户失败等）
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "认证失败：" + e.getMessage());
        }
    }
}