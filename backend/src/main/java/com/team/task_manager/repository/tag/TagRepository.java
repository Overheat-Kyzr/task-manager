package com.team.task_manager.repository.tag;

import com.team.task_manager.repository.tag.entity.TagDto;
import java.util.List;
import java.util.Optional;

public interface TagRepository {
    List<TagDto> findAll(
            Long userId
    );

    List<TagDto> findVisible(
            Long userId
    );

    Optional<TagDto> findById(
            Long tagId
    );
}
