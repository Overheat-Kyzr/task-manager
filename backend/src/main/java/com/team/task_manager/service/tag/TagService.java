package com.team.task_manager.service.tag;

import com.team.task_manager.controller.error.exception.tag.TagNotFoundException;
import com.team.task_manager.repository.tag.TagRepository;
import com.team.task_manager.repository.tag.entity.TagDto;
import com.team.task_manager.service.tag.entity.TagScope;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;

    @Transactional(readOnly = true)
    public List<TagDto> findAll(
            Long userId,
            TagScope scope
    ) {
        return switch (scope) {
            case ASSIGNABLE -> tagRepository.findAll(userId);
            case VISIBLE -> tagRepository.findVisible(userId);
        };
    }

    @Transactional(readOnly = true)
    public TagDto findById(
            Long tagId
    ) {
        return tagRepository.findById(tagId)
                .orElseThrow(() -> new TagNotFoundException(tagId));
    }
}
