package com.example.taskboard.dto.label;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LabelRequest(
        @NotBlank @Size(max = 100) String name,
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$",message = "Reng hew formatinda olmalidi mes: #FF5733") String color
) {

}
