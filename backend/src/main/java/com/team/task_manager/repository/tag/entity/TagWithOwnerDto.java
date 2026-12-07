package com.team.task_manager.repository.tag.entity;

public record TagWithOwnerDto(
        Long id,
        String name,
        Long ownerUserId,
        String ownerUsername
) {
}
