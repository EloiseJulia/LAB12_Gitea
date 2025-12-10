package com.movies.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Test", description = "测试端点")
public class TestController {

    @Operation(summary = "测试端点", description = "返回简单的测试消息，验证API是否正常工作")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功返回测试消息"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Movie API!";
    }
}