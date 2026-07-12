package com.example.taskboard.service;

import com.example.taskboard.dto.label.LabelRequest;
import com.example.taskboard.dto.label.LabelResponse;
import com.example.taskboard.entity.Label;
import com.example.taskboard.entity.User;
import com.example.taskboard.exception.ConflictException;
import com.example.taskboard.exception.NotFoundException;
import com.example.taskboard.repository.LabelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LabelService {

    private static final String DEFAULT_COLOR = "#808080";
    private final LabelRepository labelRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public LabelResponse create(LabelRequest request) {
        User user = currentUserService.getCurrentUser();

        if (labelRepository.existsByNameIgnoreCaseAndOwner(request.name(), user)) {
            throw new ConflictException("Label already exists: " + request.name());
        }
        Label label = Label.builder()
                .name(request.name())
                .color(request.color() != null ? request.color() : DEFAULT_COLOR)
                .owner(user)
                .build();
        labelRepository.save(label);
        return LabelResponse.from(label);
    }


    @Transactional(readOnly = true)
    public List<LabelResponse> findAll() {
        User user = currentUserService.getCurrentUser();
        return labelRepository.findAllByOwnerOrderByNameAsc(user).stream()
                .map(LabelResponse::from)
                .toList();
    }

    @Transactional
    public LabelResponse update(Long id,LabelRequest request) {
        User user = currentUserService.getCurrentUser();
        Label label = getOwnedLabel(id,user);

        label.setName(request.name());
        if(request.color() != null) {
            label.setColor(request.color());
        }
        labelRepository.save(label);
        return LabelResponse.from(label);

    }

    @Transactional
    public void delete(Long id) {
        User user = currentUserService.getCurrentUser();
        Label label = getOwnedLabel(id,user);
        label.setDeleted(true);
        labelRepository.save(label);
        labelRepository.delete(label);
    }

    private Label getOwnedLabel(Long id, User user) {
        return labelRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new NotFoundException("Label not found: " + id));
    }

}
