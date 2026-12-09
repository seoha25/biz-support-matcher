package com.bizsupportmatcher.backend.user.internal.service;

import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.user.CreatedUser;
import com.bizsupportmatcher.backend.user.UserApi;
import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserApiImpl implements UserApi {

    private final UserRepository userRepository;
    private final EntityManager entityManager;

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public CreatedUser createUser(
            String email,
            String encodedPassword,
            String username
    ) {

        User user = new User(email, encodedPassword, username);

        User savedUser;

        try {
            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateEmail(exception)) {
                throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
            }

            throw exception;
        }

        entityManager.refresh(savedUser);

        return new CreatedUser(
                savedUser.getUserId(),
                savedUser.getEmail(),
                savedUser.getUsername(),
                savedUser.getCreatedAt()
        );
    }

    private boolean isDuplicateEmail(
            DataIntegrityViolationException exception
    ) {

        Throwable cause = exception.getCause();

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String constraintName = violation.getConstraintName();

                return violation.getErrorCode() == 1062
                        && ("uk_users_email".equalsIgnoreCase(constraintName)
                        || "users.uk_users_email".equalsIgnoreCase(constraintName));
            }

            cause = cause.getCause();
        }

        return false;
    }
}