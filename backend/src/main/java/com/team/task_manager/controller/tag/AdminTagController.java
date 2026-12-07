package com.team.task_manager.controller.tag;

import com.team.task_manager.controller.tag.entity.TagMapper;
import com.team.task_manager.controller.tag.entity.response.TagWithOwnerResponse;
import com.team.task_manager.service.tag.TagService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {
    private final TagService tagService;
    private final TagMapper tagMapper;

    @GetMapping
    public List<TagWithOwnerResponse> findAll() {
        return tagMapper.toWithOwnerResponse(tagService.findAll());
    }
}
