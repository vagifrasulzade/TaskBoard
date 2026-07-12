package com.example.taskboard.spec;

import com.example.taskboard.entity.Label;
import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;
import com.example.taskboard.entity.User;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class TaskSpecifications {
    private TaskSpecifications() {}

    public static Specification<Task> ownedBy(User user) {
        return (root, query, cb) -> cb.equal(root.get("owner"), user);
    }

    public static Specification<Task> hasStatus (TaskStatus status) {
        if (status == null) return null;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Task> deadlineFrom(LocalDateTime from) {
        if (from == null) return null;
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("deadline"), from);
    }
    public static Specification<Task> deadlineTo(LocalDateTime to) {
        if (to == null) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("deadline"), to);
    }

    public static Specification<Task> hasLabel(Long labelId) {
        if (labelId == null) return null;
        return (root, query, cb) -> {
            query.distinct(true);
            Join<Task, Label> labels = root.join("labels");
            return cb.equal(labels.get("id"), labelId);
        };
    }

    public static Specification<Task> matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;
        String pattern = "%" + keyword.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
        );
    }
}
