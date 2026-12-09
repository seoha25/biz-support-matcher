package com.bizsupportmatcher.backend.user.internal.service;

import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.user.CreatedUser;
import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.domain.UserStatus;
import com.bizsupportmatcher.backend.user.internal.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserApiImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private UserApiImpl userApi;

    @Test
    void existsByEmail_ExistingEmail() {

        // given
        String email = "test@example.com";

        when(userRepository.existsByEmail(email))
                .thenReturn(true);

        // when
        boolean result = userApi.existsByEmail(email);

        // then
        assertThat(result).isTrue();
        verify(userRepository).existsByEmail(email);
    }

    @Test
    void existsByEmail_NonExistingEmail() {

        // given
        String email = "new@example.com";

        when(userRepository.existsByEmail(email))
                .thenReturn(false);

        // when
        boolean result = userApi.existsByEmail(email);

        // then
        assertThat(result).isFalse();
        verify(userRepository).existsByEmail(email);
    }

    @Test
    void createUser() {

        // given
        String email = "test@example.com";
        String encodedPassword = "encodedPassword";
        String username = "홍길동";

        LocalDateTime createdAt = LocalDateTime.of(
                2026, 12, 8, 10, 0
        );

        User savedUser = new User(
                email,
                encodedPassword,
                username
        );

        ReflectionTestUtils.setField(savedUser, "userId", 1L);
        ReflectionTestUtils.setField(savedUser, "createdAt", createdAt);

        when(userRepository.saveAndFlush(any(User.class)))
                .thenReturn(savedUser);

        // when
        CreatedUser result = userApi.createUser(
                email,
                encodedPassword,
                username
        );

        // then
        assertThat(result.userId()).isEqualTo(1L);
        assertThat(result.email()).isEqualTo(email);
        assertThat(result.username()).isEqualTo(username);
        assertThat(result.createdAt()).isEqualTo(createdAt);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).saveAndFlush(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getEmail()).isEqualTo(email);
        assertThat(capturedUser.getPassword()).isEqualTo(encodedPassword);
        assertThat(capturedUser.getUsername()).isEqualTo(username);
        assertThat(capturedUser.getStatus()).isEqualTo(UserStatus.ACTIVE);

        verify(entityManager).refresh(savedUser);
    }

    @Test
    void createUser_DuplicateEmail() {

        // given
        String email = "test@example.com";
        String encodedPassword = "encodedPassword";
        String username = "홍길동";

        SQLException sqlException = new SQLException(
                "Duplicate entry",
                "23000",
                1062
        );

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Constraint violation",
                        sqlException,
                        "uk_users_email"
                );

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException(
                        "Data integrity violation",
                        constraintException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(exception);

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

        verify(userRepository).saveAndFlush(any(User.class));
        verifyNoInteractions(entityManager);
    }

    @Test
    void createUser_OtherUniqueConstraint() {

        // given
        String email = "test@example.com";
        String encodedPassword = "encodedPassword";
        String username = "홍길동";

        SQLException sqlException = new SQLException(
                "Duplicate entry",
                "23000",
                1062
        );

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Constraint violation",
                        sqlException,
                        "PRIMARY"
                );

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException(
                        "Data integrity violation",
                        constraintException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(exception);

        // when & then
        assertThatThrownBy(() -> userApi.createUser(
                email,
                encodedPassword,
                username
        ))
                .isSameAs(exception);

        verify(userRepository).saveAndFlush(any(User.class));
        verifyNoInteractions(entityManager);
    }

    @Test
    void createUser_OtherConstraintViolation() {

        // given
        String email = "test@example.com";
        String encodedPassword = "encodedPassword";
        String username = "홍길동";

        SQLException sqlException = new SQLException(
                "Column cannot be null",
                "23000",
                1048
        );

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Constraint violation",
                        sqlException,
                        "username"
                );

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException(
                        "Data integrity violation",
                        constraintException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(exception);

        // when & then
        assertThatThrownBy(() -> userApi.createUser(
                email,
                encodedPassword,
                username
        ))
                .isSameAs(exception);

        verify(userRepository).saveAndFlush(any(User.class));
        verifyNoInteractions(entityManager);
    }
}