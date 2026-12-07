package com.team.task_manager.controller.error.exception.tag;

public class TagAlreadyExistsException extends RuntimeException {
    public TagAlreadyExistsException() {
        super("A personal tag with this name already exists");
    }
}
