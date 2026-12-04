package com.team.task_manager.repository.user;

import com.team.task_manager.repository.user.entity.UserDto;
import java.util.Optional;

public interface UserRepository {
    Optional<UserDto> findById(
            Long userId
    );

    Optional<UserDto> findByUsername(
            String username
    );

    UserDto create(
            String username,
            String passwordHash
    );
}
