package com.freshstart.service;

import com.freshstart.dto.request.ChecklistCreateRequest;
import com.freshstart.dto.request.ChecklistItemRequest;
import com.freshstart.dto.response.ChecklistItemResponse;
import com.freshstart.dto.response.ChecklistResponse;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.Checklist;
import com.freshstart.model.ChecklistItem;
import com.freshstart.model.OnboardingGuide;
import com.freshstart.model.Student;
import com.freshstart.repository.ChecklistItemRepository;
import com.freshstart.repository.ChecklistRepository;
import com.freshstart.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChecklistService {

    private final ChecklistRepository checklistRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final StudentRepository studentRepository;
    private final OnboardingGuideService onboardingGuideService;

    public ChecklistService(ChecklistRepository checklistRepository,
                            ChecklistItemRepository checklistItemRepository,
                            StudentRepository studentRepository,
                            OnboardingGuideService onboardingGuideService) {
        this.checklistRepository = checklistRepository;
        this.checklistItemRepository = checklistItemRepository;
        this.studentRepository = studentRepository;
        this.onboardingGuideService = onboardingGuideService;
    }

    @Transactional(readOnly = true)
    public List<ChecklistResponse> getStudentChecklists(Long studentId) {
        return checklistRepository.findByStudentUserId(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChecklistResponse getChecklist(Long checklistId, Long studentId) {
        Checklist checklist = findOwnedChecklist(checklistId, studentId);
        return toResponse(checklist);
    }

    @Transactional
    public ChecklistResponse createChecklist(ChecklistCreateRequest request, Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Checklist checklist = new Checklist();
        checklist.setTitle(request.title());
        checklist.setStudent(student);

        if (request.onboardingGuideId() != null) {
            OnboardingGuide guide = onboardingGuideService.findEntityById(request.onboardingGuideId());
            checklist.setOnboardingGuide(guide);
            if (guide.getDefaultTasks() != null) {
                for (String task : guide.getDefaultTasks()) {
                    ChecklistItem item = new ChecklistItem();
                    item.setDescription(task);
                    checklist.addItem(item);
                }
            }
        }

        if (request.customItems() != null) {
            for (String customTask : request.customItems()) {
                if (customTask != null && !customTask.isBlank()) {
                    ChecklistItem item = new ChecklistItem();
                    item.setDescription(customTask.trim());
                    checklist.addItem(item);
                }
            }
        }

        return toResponse(checklistRepository.save(checklist));
    }

    @Transactional
    public ChecklistResponse addItem(Long checklistId, ChecklistItemRequest request, Long studentId) {
        Checklist checklist = findOwnedChecklist(checklistId, studentId);
        ChecklistItem item = new ChecklistItem();
        item.setDescription(request.description());
        checklist.addItem(item);
        return toResponse(checklistRepository.save(checklist));
    }

    @Transactional
    public ChecklistResponse toggleItemCompletion(Long checklistId, Long itemId, boolean completed, Long studentId) {
        Checklist checklist = findOwnedChecklist(checklistId, studentId);
        ChecklistItem item = checklistItemRepository.findByItemIdAndChecklistStudentUserId(itemId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist item not found"));

        if (!item.getChecklist().getChecklistId().equals(checklist.getChecklistId())) {
            throw new ResourceNotFoundException("Item does not belong to the specified checklist");
        }

        if (completed) {
            item.markCompleted();
        } else {
            item.markIncomplete();
        }
        checklistItemRepository.save(item);
        return toResponse(checklist);
    }

    @Transactional
    public ChecklistResponse removeItem(Long checklistId, Long itemId, Long studentId) {
        Checklist checklist = findOwnedChecklist(checklistId, studentId);
        ChecklistItem item = checklistItemRepository.findByItemIdAndChecklistStudentUserId(itemId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist item not found"));

        if (!item.getChecklist().getChecklistId().equals(checklist.getChecklistId())) {
            throw new ResourceNotFoundException("Item does not belong to the specified checklist");
        }

        checklist.removeItem(item);
        return toResponse(checklistRepository.save(checklist));
    }

    @Transactional
    public void deleteChecklist(Long checklistId, Long studentId) {
        Checklist checklist = findOwnedChecklist(checklistId, studentId);
        checklistRepository.delete(checklist);
    }

    private Checklist findOwnedChecklist(Long checklistId, Long studentId) {
        return checklistRepository.findByChecklistIdAndStudentUserId(checklistId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist not found with id: " + checklistId));
    }

    private ChecklistResponse toResponse(Checklist checklist) {
        List<ChecklistItemResponse> itemResponses = checklist.getItems().stream()
                .map(i -> new ChecklistItemResponse(i.getItemId(), i.getDescription(), i.isCompleted()))
                .toList();

        return new ChecklistResponse(
                checklist.getChecklistId(),
                checklist.getTitle(),
                checklist.getCreatedDate(),
                checklist.getOnboardingGuide() != null ? checklist.getOnboardingGuide().getGuideId() : null,
                checklist.calculateProgress(),
                itemResponses
        );
    }
}
