package com.bizsupportmatcher.backend.user.internal.repository;

import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "test@example.com",
                "test-encoded-password",
                "테스트회원"
        );
    }

    @Test
    void saveUser() {
        User savedUser = userRepository.saveAndFlush(user);

        assertThat(savedUser.getUserId()).isNotNull();
        assertThat(savedUser.getEmail()).isEqualTo(user.getEmail());
        assertThat(savedUser.getUsername()).isEqualTo("테스트회원");
        assertThat(savedUser.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void findByEmail() {
        userRepository.saveAndFlush(user);

        Optional<User> result =
                userRepository.findByEmail(user.getEmail());

        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo(user.getUserId());
    }

    @Test
    void findByEmailNotFound() {
        Optional<User> result =
                userRepository.findByEmail("notfound@example.com");

        assertThat(result).isEmpty();
    }

    @Test
    void existsByEmail() {
        userRepository.saveAndFlush(user);

        boolean result =
                userRepository.existsByEmail(user.getEmail());

        assertThat(result).isTrue();
    }

    @Test
    void existsByEmailNotFound() {
        boolean result =
                userRepository.existsByEmail("notfound@example.com");

        assertThat(result).isFalse();
    }

    @Test
    void duplicateEmail() {
        userRepository.saveAndFlush(user);

        User duplicateUser = new User(
                user.getEmail(),
                "another-test-encoded-password",
                "중복회원"
        );

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(duplicateUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}