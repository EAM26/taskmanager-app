package com.emcode.taskmanager.dto;

import com.emcode.taskmanager.model.ProjectStatus;

public record ProjectBasicResponse(
        Long id,
        String title,
        String description,
        ProjectStatus status,
        Long userId
) {
}
