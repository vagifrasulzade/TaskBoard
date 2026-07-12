package com.example.taskboard.service;

import com.example.taskboard.dto.task.StatusUpdateRequest;
import com.example.taskboard.dto.task.TaskRequest;
import com.example.taskboard.dto.task.TaskResponse;
import com.example.taskboard.entity.Label;
import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;
import com.example.taskboard.entity.User;
import com.example.taskboard.exception.NotFoundException;
import com.example.taskboard.repository.LabelRepository;
import com.example.taskboard.repository.TaskRepository;
import com.example.taskboard.spec.TaskSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final LabelRepository labelRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public TaskResponse create(TaskRequest request){
        User user = currentUserService.getCurrentUser();

        Task task = Task.builder()
                .title(request.title())
                .description(request.description())
                .deadline(request.deadline())
                .status(TaskStatus.TODO)
                .owner(user)
                .labels(resolveLabels(request.labelIds(), user))
                .build();

        Task savedTask = taskRepository.save(task);
        return TaskResponse.from(savedTask);

    }
    @Transactional(readOnly = true)
    public TaskResponse findById(Long id){
        User user = currentUserService.getCurrentUser();
        return TaskResponse.from(getOwnedTask(id, user));
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> search(TaskStatus status,
                                     Long labelId,
                                     LocalDateTime deadlineFrom,
                                     LocalDateTime deadlineTo,
                                     String keyword,
                                     Pageable pageable)
    {
        User user = currentUserService.getCurrentUser();
        Specification<Task> spec = Specification
                        .where(TaskSpecifications.ownedBy(user)
                        .and(TaskSpecifications.hasStatus(status))
                        .and(TaskSpecifications.hasLabel(labelId))
                        .and(TaskSpecifications.deadlineFrom(deadlineFrom))
                        .and(TaskSpecifications.deadlineTo(deadlineTo))
                        .and(TaskSpecifications.matchesKeyword(keyword)));

        return taskRepository.findAll(spec,pageable).map(TaskResponse::from);
    }

    @Transactional
    public TaskResponse update(Long id,TaskRequest request){
        User user = currentUserService.getCurrentUser();
        Task task = getOwnedTask(id, user);

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDeadline(request.deadline());
        task.setLabels(resolveLabels(request.labelIds(), user));

        taskRepository.save(task);
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateStatus(Long id,StatusUpdateRequest request){
        User user = currentUserService.getCurrentUser();
        Task task = getOwnedTask(id, user);
        task.setStatus(request.status());
        taskRepository.save(task);
        return TaskResponse.from(task);
    }
    @Transactional
    public TaskResponse delete(Long id){
        User user = currentUserService.getCurrentUser();
        Task task = getOwnedTask(id, user);
        taskRepository.delete(task);
        return TaskResponse.from(task);
    }

    private Task getOwnedTask(Long id, User user){
        return taskRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new NotFoundException("Task tapılmadı: " + id));
    }

    private Set<Label> resolveLabels(Set<Long> labelIds, User user) {
        if(labelIds == null || labelIds.isEmpty()){
            return new HashSet<Label>();
        }
        Set<Label> labels = labelRepository.findAllByIdInAndOwner(labelIds, user);
        if(labels.size() != labelIds.size()){
            throw new IllegalArgumentException("Some labels do not belong to the current user");
        }
        return new HashSet<>(labels);
    }
}
