package com.example.taskboard.service;

import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;
import com.example.taskboard.entity.User;
import com.example.taskboard.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CsvExportService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final TaskRepository taskRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public String exportCompletedTasks(){
        User user = currentUserService.getCurrentUser();
        List<Task> tasks = taskRepository.findAllByOwnerAndStatus(user, TaskStatus.DONE);
        String header = "id,title,description,deadline,created_at,updated_at";
        String rows = tasks.stream()
                .map(t -> String.join(",",
                        String.valueOf(t.getId()),
                        escape(t.getTitle()),
                        escape(t.getDescription()),
                        t.getDeadline() != null ? t.getDeadline().format(FMT) : "",
                        t.getCreatedAt().format(FMT),
                        t.getUpdatedAt().format(FMT)))
                .collect(Collectors.joining("\n"));
        return header + "\n" + rows;
    }

    private String escape(String value){
        if(value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
