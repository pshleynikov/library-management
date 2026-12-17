package com.pavel.library_management.controller;

import com.pavel.library_management.entity.Role;
import com.pavel.library_management.entity.User;
import com.pavel.library_management.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        User admin = new User("admin@library.com", passwordEncoder.encode("password123"),
                "Администратор", "Системы");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }

    @Test
    void login_WithValidCredentials_ShouldReturn200AndRole() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@library.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@library.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void login_WithWrongPassword_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@library.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WithUnknownEmail_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@library.com\",\"password\":\"password123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WithEmptyBody_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WithoutLogin_ShouldReturn201AndNotExposePassword() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"new@library.com","password":"password123",
                                 "firstName":"Новый","lastName":"Читатель"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new@library.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getUsers_AsUser_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/users").with(asUser()))
                .andExpect(status().isForbidden());
    }

    @Test
    void getUsers_AsAdmin_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/users").with(asAdmin()))
                .andExpect(status().isOk());
    }
}