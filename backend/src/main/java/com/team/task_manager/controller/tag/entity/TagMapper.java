package com.team.task_manager.controller.tag.entity;

import com.team.task_manager.controller.tag.entity.response.TagResponse;
import com.team.task_manager.repository.tag.entity.TagDto;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {

    public List<TagResponse> toResponse(
            List<TagDto> tags
    ) {
        return tags.stream()
                .map(
                        tag -> new TagResponse(
                                tag.id(),
                                tag.name(),
                                tag.ownerUserId()
                        )
                )
                .toList();
    }
}
