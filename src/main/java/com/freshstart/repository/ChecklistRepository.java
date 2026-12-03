package com.freshstart.repository;

import com.freshstart.model.Checklist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChecklistRepository extends JpaRepository<Checklist, Long> {
    List<Checklist> findByStudentUserId(Long studentId);
    Optional<Checklist> findByChecklistIdAndStudentUserId(Long checklistId, Long studentId);
}
