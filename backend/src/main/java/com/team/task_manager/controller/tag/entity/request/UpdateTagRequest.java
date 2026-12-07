package com.team.task_manager.controller.tag.entity.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTagRequest(
        @NotBlank(message = "Название тега не должно быть пустым")
        @Size(
                max = 50,
                message = "Название тега должно содержать не больше 50 символов"
        )
        String name
) {
}
