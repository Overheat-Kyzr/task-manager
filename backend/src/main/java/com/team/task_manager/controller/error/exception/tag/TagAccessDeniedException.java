package com.team.task_manager.controller.error.exception.tag;

public class TagAccessDeniedException extends RuntimeException {
    public TagAccessDeniedException(
            Long tagId
    ) {
        super("Access to tag is denied: " + tagId);
    }
}
