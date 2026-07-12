package com.example.taskboard.dto.task;

import com.example.taskboard.dto.label.LabelResponse;
import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        LocalDateTime deadline,
        List<LabelResponse> labels,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDeadline(),
                task.getLabels().stream()
                        .map(LabelResponse::from)
                        .sorted(Comparator.comparing(LabelResponse::name))
                        .toList(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
