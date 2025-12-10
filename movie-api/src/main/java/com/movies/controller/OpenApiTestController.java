package com.movies.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/openapi-test")
@Tag(name = "OpenAPI Test", description = "Test endpoints for OpenAPI documentation")
public class OpenApiTestController {

    @Operation(summary = "Simple test endpoint", description = "Returns a simple message to test OpenAPI")
    @GetMapping("/simple")
    public String simpleTest() {
        return "OpenAPI test endpoint is working";
    }

    @Operation(summary = "Test with response", description = "Returns a structured response")
    @GetMapping("/json")
    public TestResponse jsonTest() {
        return new TestResponse("Test", "OpenAPI JSON response", 200);
    }

    static class TestResponse {
        private String name;
        private String message;
        private int status;

        public TestResponse(String name, String message, int status) {
            this.name = name;
            this.message = message;
            this.status = status;
        }

        public String getName() { return name; }
        public String getMessage() { return message; }
        public int getStatus() { return status; }
    }
}
