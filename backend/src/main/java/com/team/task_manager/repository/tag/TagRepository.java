package com.team.task_manager.repository.tag;

import com.team.task_manager.repository.tag.entity.TagWithOwnerDto;
import java.util.List;
import java.util.Optional;

public interface TagRepository {
    List<TagWithOwnerDto> findAll();

    List<TagWithOwnerDto> findAll(
            Long userId
    );

    List<TagWithOwnerDto> findVisible(
            Long userId
    );

    boolean existsById(
            Long tagId
    );

    Optional<TagWithOwnerDto> findById(
            Long tagId
    );
}
