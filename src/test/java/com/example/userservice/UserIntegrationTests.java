package com.example.userservice;

import com.example.userservice.dto.LoginRequest;
import com.example.userservice.dto.SignupRequest;
import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserIntegrationTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        private String adminToken;
        private String userToken;
        private Long userId;

        @BeforeEach
        public void setup() throws Exception {
                userRepository.deleteAll();

                // Register and Login Admin
                SignupRequest adminSignup = new SignupRequest();
                adminSignup.setUsername("admin");
                adminSignup.setPassword("admin123");
                adminSignup.setEmail("admin@example.com");
                adminSignup.setRoles(Set.of("ROLE_ADMIN"));
                mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(adminSignup)));

                MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new LoginRequest() {
                                        {
                                                setUsername("admin");
                                                setPassword("admin123");
                                        }
                                })))
                                .andReturn();
                adminToken = "Bearer " + objectMapper.readTree(adminLoginResult.getResponse().getContentAsString())
                                .get("access_token").asText();

                // Register and Login User
                SignupRequest userSignup = new SignupRequest();
                userSignup.setUsername("user");
                userSignup.setPassword("user123");
                userSignup.setEmail("user@example.com");
                userSignup.setRoles(Set.of("ROLE_USER"));
                mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userSignup)));

                MvcResult userLoginResult = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new LoginRequest() {
                                        {
                                                setUsername("user");
                                                setPassword("user123");
                                        }
                                })))
                                .andReturn();
                userToken = "Bearer "
                                + objectMapper.readTree(userLoginResult.getResponse().getContentAsString())
                                                .get("access_token").asText();

                User user = userRepository.findByUsername("user").get();
                userId = user.getId();
        }

        @Test
        public void testGetUserById() throws Exception {
                // User accessing own profile
                mockMvc.perform(get("/api/users/" + userId)
                                .header("Authorization", userToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.username").value("user"));

                // Admin accessing any profile
                mockMvc.perform(get("/api/users/" + userId)
                                .header("Authorization", adminToken))
                                .andExpect(status().isOk());
        }

        @Test
        public void testUpdateUser() throws Exception {
                UpdateUserRequest updateRequest = new UpdateUserRequest();
                updateRequest.setEmail("newuser@example.com");

                mockMvc.perform(put("/api/users/" + userId)
                                .header("Authorization", userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.email").value("newuser@example.com"));
        }

        @Test
        public void testDeleteUserAsAdmin() throws Exception {
                mockMvc.perform(delete("/api/users/" + userId)
                                .header("Authorization", adminToken))
                                .andExpect(status().isOk());
        }

        @Test
        public void testDeleteUserAsUserFails() throws Exception {
                mockMvc.perform(delete("/api/users/" + userId)
                                .header("Authorization", userToken))
                                .andExpect(status().isForbidden());
        }
}
