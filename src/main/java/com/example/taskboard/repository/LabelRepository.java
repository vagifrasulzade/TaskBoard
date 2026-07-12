package com.example.taskboard.repository;

import com.example.taskboard.entity.Label;
import com.example.taskboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface LabelRepository extends JpaRepository<Label, Long> {
    List<Label> findAllByOwnerOrderByNameAsc(User owner);
    Optional<Label> findByIdAndOwner(Long id, User owner);
    boolean existsByNameIgnoreCaseAndOwner(String name, User owner);
    Set<Label> findAllByIdInAndOwner(Set<Long> ids, User owner);
}
