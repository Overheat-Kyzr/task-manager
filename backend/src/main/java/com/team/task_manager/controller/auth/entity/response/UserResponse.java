package com.team.task_manager.controller.auth.entity.response;

import com.team.task_manager.repository.user.entity.UserRole;

public record UserResponse(
        Long id,
        String username,
        UserRole role
) {
}
