package com.example.taskboard.controller;


import com.example.taskboard.dto.label.LabelRequest;
import com.example.taskboard.dto.label.LabelResponse;
import com.example.taskboard.service.LabelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/labels")
@RequiredArgsConstructor
@Tag(name = "Labels")
public class LabelController {
    private final LabelService labelService;

    @PostMapping
    public ResponseEntity<LabelResponse> create(@Valid @RequestBody LabelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(labelService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<LabelResponse>> findAll() {
        return ResponseEntity.ok(labelService.findAll());
    }
    @PutMapping("/{id}")
    public ResponseEntity<LabelResponse> update(@PathVariable Long id, @Valid @RequestBody LabelRequest request) {
        return ResponseEntity.ok(labelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        labelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

