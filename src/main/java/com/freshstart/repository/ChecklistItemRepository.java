package com.freshstart.repository;

import com.freshstart.model.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Long> {
    Optional<ChecklistItem> findByItemIdAndChecklistStudentUserId(Long itemId, Long studentId);
}
