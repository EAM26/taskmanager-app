package com.emcode.taskmanager.error;

public class TaskProjectOwnerMismatchException extends RuntimeException{
    public TaskProjectOwnerMismatchException() {
        super("Cannot move task to a project owned by another user");
    }
}
