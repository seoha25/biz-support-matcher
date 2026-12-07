package com.bizsupportmatcher.backend.user.internal.controller;

import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "controller-test@example.com",
                "test-encoded-password",
                "테스트회원"
        );

        userRepository.saveAndFlush(user);
        entityManager.refresh(user);
    }

    @Test
    void getUser() throws Exception {
        mockMvc.perform(get("/api/users/{userId}", user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.getUserId()))
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.username").value(user.getUsername()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
    }

    @Test
    void updateUser() throws Exception {
        mockMvc.perform(patch("/api/users/{userId}", user.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "변경된 이름"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("변경된 이름"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());

        entityManager.flush();
        entityManager.clear();

        User updatedUser = userRepository.findById(user.getUserId())
                .orElseThrow();

        assertThat(updatedUser.getUsername()).isEqualTo("변경된 이름");
    }

    @Test
    void updateUserWithEmptyUsername() throws Exception {
        mockMvc.perform(patch("/api/users/{userId}", user.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUserWithBlankUsername() throws Exception {
        mockMvc.perform(patch("/api/users/{userId}", user.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUserWithNullUsername() throws Exception {
        mockMvc.perform(patch("/api/users/{userId}", user.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUserWithTooLongUsername() throws Exception {
        String longUsername = "a".repeat(51);

        mockMvc.perform(patch("/api/users/{userId}", user.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "%s"
                                }
                                """.formatted(longUsername)))
                .andExpect(status().isBadRequest());
    }
}