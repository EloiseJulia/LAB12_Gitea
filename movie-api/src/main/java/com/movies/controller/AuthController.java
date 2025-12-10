package com.movies.controller;

import com.movies.dto.LoginRequest;
import com.movies.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "用户注册和登录认证")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册新用户", description = "创建一个新的用户账户")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "用户注册成功"),
        @ApiResponse(responseCode = "400", description = "请求参数无效或用户名已存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody LoginRequest req) {
        authService.register(req);
        return ResponseEntity.status(201).build();
    }

    @Operation(summary = "用户登录", description = "登录用户并获取JWT令牌")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功，返回JWT令牌"),
        @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
        @ApiResponse(responseCode = "400", description = "请求参数无效"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) throws Exception {
        String token = authService.login(req);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    public static class TokenResponse {
        private final String token;
        public TokenResponse(String token) { this.token = token; }
        public String getToken() { return token; }
    }
}