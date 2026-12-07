package com.bizsupportmatcher.backend.user.internal.service;

import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.domain.UserStatus;
import com.bizsupportmatcher.backend.user.internal.dto.UserResponse;
import com.bizsupportmatcher.backend.user.internal.dto.UserUpdateRequest;
import com.bizsupportmatcher.backend.user.internal.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "service-test@example.com",
                "test-encoded-password",
                "테스트회원"
        );

        userRepository.saveAndFlush(user);
    }

    @Test
    void getUser() {
        UserResponse response = userService.getUser(user.getUserId());

        assertThat(response.userId()).isEqualTo(user.getUserId());
        assertThat(response.email()).isEqualTo(user.getEmail());
        assertThat(response.username()).isEqualTo(user.getUsername());
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void getUserNotFound() {
        assertThatThrownBy(() -> userService.getUser(-1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("존재하지 않는 회원입니다.");
    }

    @Test
    void updateUser() {
        UserUpdateRequest request =
                new UserUpdateRequest("변경된 이름");

        UserResponse response =
                userService.updateUser(user.getUserId(), request);

        assertThat(response.username()).isEqualTo("변경된 이름");

        entityManager.flush();
        entityManager.clear();

        User updatedUser = userRepository.findById(user.getUserId())
                .orElseThrow();

        assertThat(updatedUser.getUsername()).isEqualTo("변경된 이름");
    }

    @Test
    void updateUserNotFound() {
        UserUpdateRequest request =
                new UserUpdateRequest("변경된 이름");

        assertThatThrownBy(() -> userService.updateUser(-1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("존재하지 않는 회원입니다.");
    }

    @Test
    void updateUserWithDuplicateUsername() {
        User anotherUser = new User(
                "another-service-test@example.com",
                "test-encoded-password",
                "동일한 이름"
        );

        userRepository.saveAndFlush(anotherUser);

        UserUpdateRequest request =
                new UserUpdateRequest("동일한 이름");

        UserResponse response =
                userService.updateUser(user.getUserId(), request);

        assertThat(response.username()).isEqualTo(anotherUser.getUsername());

        entityManager.flush();
        entityManager.clear();

        User updatedUser = userRepository.findById(user.getUserId())
                .orElseThrow();

        User existingUser = userRepository.findById(anotherUser.getUserId())
                .orElseThrow();

        assertThat(updatedUser.getUsername())
                .isEqualTo(existingUser.getUsername());

        assertThat(updatedUser.getUserId())
                .isNotEqualTo(existingUser.getUserId());
    }
}