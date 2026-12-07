package com.team.task_manager.repository.tag;

import com.team.task_manager.repository.tag.entity.TagWithOwnerDto;
import com.team.task_manager.repository.tag.entity.TagDto;
import java.util.List;
import java.util.Optional;

public interface TagRepository {
    Optional<TagDto> create(
            String name,
            Long ownerUserId
    );

    boolean update(
            Long tagId,
            String name
    );

    void deleteById(
            Long tagId
    );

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
