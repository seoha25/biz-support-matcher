package com.bizsupportmatcher.backend.user.internal.service;

import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.user.CreatedUser;
import com.bizsupportmatcher.backend.user.UserApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class UserApiIntegrationTest {

    @Autowired
    private UserApi userApi;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final String email =
            "integration-" + UUID.randomUUID() + "@example.com";

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update(
                "DELETE FROM users WHERE email = ?",
                email
        );
    }

    @Test
    void createUser_DuplicateEmail() {

        // given
        String encodedPassword = "encodedPassword";
        String username = "홍길동";

        CreatedUser createdUser = userApi.createUser(
                email,
                encodedPassword,
                username
        );

        assertThat(createdUser.userId()).isNotNull();
        assertThat(userApi.existsByEmail(email)).isTrue();

        // when & then
        assertThatThrownBy(() -> userApi.createUser(
                email,
                encodedPassword,
                username
        ))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        e -> assertThat(e.getErrorCode())
                                .isEqualTo(ErrorCode.DUPLICATE_EMAIL)
                )
                .hasMessage(ErrorCode.DUPLICATE_EMAIL.getMessage());

        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Long.class,
                email
        );

        assertThat(count).isEqualTo(1L);
    }
}