package com.team.task_manager.controller.tag.entity.response;

public record TagWithOwnerResponse(
        Long id,
        String name,
        Long ownerUserId,
        String ownerUsername
) {
}
