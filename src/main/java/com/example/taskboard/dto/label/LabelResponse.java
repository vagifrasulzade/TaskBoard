package com.example.taskboard.dto.label;

import com.example.taskboard.entity.Label;

public record LabelResponse(
        Long id,
        String name,
        String color
) {
    public static  LabelResponse from(Label label) {
        return new LabelResponse(label.getId(), label.getName(), label.getColor());
    }
}
