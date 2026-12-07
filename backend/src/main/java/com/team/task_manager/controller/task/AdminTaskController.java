package com.team.task_manager.controller.task;

import com.team.task_manager.controller.entity.response.AlgorithmResponse;
import com.team.task_manager.controller.task.entity.TaskMapper;
import com.team.task_manager.controller.task.entity.request.CreateAdminTaskRequest;
import com.team.task_manager.controller.task.entity.request.TaskListRequest;
import com.team.task_manager.controller.task.entity.request.UpdateTaskRequest;
import com.team.task_manager.controller.task.entity.response.TaskDetailsResponse;
import com.team.task_manager.controller.task.entity.response.TaskListItemResponse;
import com.team.task_manager.service.task.TaskMemberService;
import com.team.task_manager.service.task.TaskService;
import com.team.task_manager.service.user.UserService;
import com.team.task_manager.service.security.entity.AuthenticatedUser;
import com.team.task_manager.service.task.entity.sort.SortAlgorithm;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/tasks")
@RequiredArgsConstructor
@Validated
public class AdminTaskController {
    private final TaskService taskService;
    private final TaskMemberService taskMemberService;
    private final TaskMapper taskMapper;
    private final UserService userService;

    @GetMapping
    public AlgorithmResponse<List<TaskListItemResponse>> findAll(
            @RequestParam(required = false)
            @Min(
                    value = 1,
                    message = "Идентификатор пользователя должен быть положительным"
            )
            Long userId,
            @Valid
            @ModelAttribute
            TaskListRequest request,
            @RequestParam(defaultValue = "MERGE")
            SortAlgorithm algorithm,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        return taskMapper.toListResponse(
                taskService.findAll(
                        userService.findById(user.id()), userId,
                        taskMapper.toFilterCriteria(request), request.sortBy(), request.direction(),
                        algorithm
                )
        );
    }

    @GetMapping("/{taskId}")
    public TaskDetailsResponse findById(
            @PathVariable
            @Min(
                    value = 1,
                    message = "Идентификатор задачи должен быть положительным"
            )
            Long taskId,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        var currentUser = userService.findById(user.id());
        return taskMapper.toDetailsResponse(
                taskService.findById(taskId, currentUser),
                taskMemberService.findAll(taskId, currentUser)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDetailsResponse create(
            @Valid
            @RequestBody
            CreateAdminTaskRequest request,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        var currentUser = userService.findById(user.id());
        var task = taskService.create(taskMapper.toCreateDto(request), request.ownerUserId());
        return taskMapper
                .toDetailsResponse(task, taskMemberService.findAll(task.id(), currentUser));
    }

    @PatchMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(
            @PathVariable
            @Min(
                    value = 1,
                    message = "Идентификатор задачи должен быть положительным"
            )
            Long taskId,
            @Valid
            @RequestBody
            UpdateTaskRequest request,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        taskService
                .update(taskId, taskMapper.toUpdateDto(request), userService.findById(user.id()));
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable
            @Min(
                    value = 1,
                    message = "Идентификатор задачи должен быть положительным"
            )
            Long taskId,
            @AuthenticationPrincipal
            AuthenticatedUser user
    ) {
        taskService.delete(taskId, userService.findById(user.id()));
    }
}
