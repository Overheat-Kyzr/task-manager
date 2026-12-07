package com.team.task_manager.controller.tag;

import com.team.task_manager.controller.tag.entity.TagMapper;
import com.team.task_manager.controller.tag.entity.request.CreateTagRequest;
import com.team.task_manager.controller.tag.entity.response.TagResponse;
import com.team.task_manager.service.tag.TagService;
import com.team.task_manager.service.tag.entity.TagScope;
import com.team.task_manager.service.security.entity.AuthenticatedUser;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;
    private final TagMapper tagMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse create(
            @Valid
            @RequestBody
            CreateTagRequest request,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        return tagMapper.toResponse(tagService.create(request.name(), user.id()));
    }

    @GetMapping
    public List<TagResponse> findAll(
            @RequestParam(defaultValue = "ASSIGNABLE")
            TagScope scope,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        return tagMapper.toResponse(tagService.findAll(user.id(), scope));
    }
}
