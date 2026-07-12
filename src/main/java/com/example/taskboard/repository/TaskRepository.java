package com.example.taskboard.repository;

import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;
import com.example.taskboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    Optional<Task> findByIdAndOwner(Long id, User owner);
    List<Task> findAllByOwnerAndStatus(User owner, TaskStatus status);
    List<Task> findAllByDeadlineBetweenAndReminderSentFalseAndStatusNot(
            LocalDateTime from, LocalDateTime to, TaskStatus excludedStatus);
}
