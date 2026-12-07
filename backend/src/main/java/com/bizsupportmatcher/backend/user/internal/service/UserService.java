package com.bizsupportmatcher.backend.user.internal.service;

import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.dto.UserResponse;
import com.bizsupportmatcher.backend.user.internal.dto.UserUpdateRequest;
import com.bizsupportmatcher.backend.user.internal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getUser(Long userId) {
        User user = findUserById(userId);

        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUser(
            Long userId, UserUpdateRequest request
    ) {
        User user = findUserById(userId);

        user.changeUsername(request.username());

        return UserResponse.from(user);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 회원입니다."
                        )
                );
    }
}