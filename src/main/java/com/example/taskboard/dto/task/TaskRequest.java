package com.example.taskboard.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

public record TaskRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        LocalDateTime deadline,
        Set<Long> labelIds
) {
}
