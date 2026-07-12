package com.example.taskboard.dto.task;

import com.example.taskboard.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
      @NotNull TaskStatus status
) {
}
