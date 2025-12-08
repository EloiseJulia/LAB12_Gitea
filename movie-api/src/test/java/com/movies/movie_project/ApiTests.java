package com.movies.movie_project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.LoginRequest;
import com.movies.dto.RegisterRequest;
import com.movies.dto.LoginResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
public class ApiTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private MovieRepository movieRepository;

        private String userToken;
        private String adminToken;

        @BeforeEach
        public void setup() throws Exception {
                // Clear data to ensure clean state
                userRepository.deleteAll();
                movieRepository.deleteAll();

                // Create initial movie
                movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));

                // Register User
                RegisterRequest userReg = new RegisterRequest("testuser", "password", "user@test.com");
                mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userReg)))
                                .andExpect(status().isOk());

                // Login User
                LoginRequest userLogin = new LoginRequest();
                userLogin.setUsername("testuser");
                userLogin.setPassword("password");
                MvcResult userResult = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userLogin)))
                                .andExpect(status().isOk())
                                .andReturn();
                String userResponse = userResult.getResponse().getContentAsString();
                userToken = objectMapper.readValue(userResponse, LoginResponse.class).getToken();

                // Register Admin
                RegisterRequest adminReg = new RegisterRequest("admin", "admin123", "admin@test.com");

                // Re-register as admin user (will be USER role initially)
                mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(adminReg)))
                                .andExpect(status().isOk());

                // Update to ADMIN role in DB
                var adminUser = userRepository.findByUsername("admin").get();
                adminUser.setRole("ADMIN");
                userRepository.save(adminUser);

                // Login Admin
                LoginRequest adminLogin = new LoginRequest();
                adminLogin.setUsername("admin");
                adminLogin.setPassword("admin123");
                MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(adminLogin)))
                                .andExpect(status().isOk())
                                .andReturn();
                String adminResponse = adminResult.getResponse().getContentAsString();
                adminToken = objectMapper.readValue(adminResponse, LoginResponse.class).getToken();
        }

        @Test
        public void testRegisterDuplicateUser() throws Exception {
                RegisterRequest req = new RegisterRequest("testuser", "password", "user@test.com");
                mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Username is already taken"));
        }

        @Test
        public void testLoginWrongPassword() throws Exception {
                LoginRequest req = new LoginRequest();
                req.setUsername("testuser");
                req.setPassword("wrongpassword");

                mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        public void testAccessMoviesNoToken() throws Exception {
                mockMvc.perform(get("/api/movies"))
                                .andExpect(status().isForbidden());
        }

        @Test
        public void testAccessMoviesWithToken() throws Exception {
                mockMvc.perform(get("/api/movies")
                                .header("Authorization", "Bearer " + userToken))
                                .andExpect(status().isOk());
        }

        @Test
        public void testDeleteMovieAsUser() throws Exception {
                // Find movie ID
                Long id = movieRepository.findAll().get(0).getId();

                mockMvc.perform(delete("/api/movies/" + id)
                                .header("Authorization", "Bearer " + userToken))
                                .andExpect(status().isForbidden()); // 403 Forbidden
        }

        @Test
        public void testDeleteMovieAsAdmin() throws Exception {
                // Find movie ID
                Long id = movieRepository.findAll().get(0).getId();

                mockMvc.perform(delete("/api/movies/" + id)
                                .header("Authorization", "Bearer " + adminToken))
                                .andExpect(status().isNoContent());
        }
}
