package com.example.taskboard.service;

import com.example.taskboard.entity.Task;
import com.example.taskboard.entity.TaskStatus;
import com.example.taskboard.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {
    private final TaskRepository taskRepository;

    @Scheduled(fixedRate = 30 * 60 * 1000)
    @Transactional
    public void sendDeadLineReminders(){
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in24Hours = now.plusHours(24);

        List<Task> upcoming = taskRepository.findAllByDeadlineBetweenAndReminderSentFalseAndStatusNot(now, in24Hours, TaskStatus.DONE);
        for(Task task : upcoming){
            log.info("REMINDER: Task '{}' (id={}) is approaching its deadline: {} — owner: {}",
                    task.getTitle(), task.getId(), task.getDeadline(), task.getOwner().getEmail());
            task.setReminderSent(true);
        }
        if(!upcoming.isEmpty()){
            log.info("Reminder sent for {} tasks", upcoming.size());
        }
    }
}
