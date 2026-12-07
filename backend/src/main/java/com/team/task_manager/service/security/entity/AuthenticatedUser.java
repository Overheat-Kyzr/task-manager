package com.team.task_manager.service.security.entity;

import com.team.task_manager.repository.user.entity.UserRole;
import java.io.Serializable;

public record AuthenticatedUser(
        Long id,
        String username,
        UserRole role
) implements Serializable {
}
