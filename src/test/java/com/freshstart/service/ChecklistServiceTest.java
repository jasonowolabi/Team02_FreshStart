package com.freshstart.service;

import com.freshstart.dto.request.ChecklistCreateRequest;
import com.freshstart.dto.response.ChecklistResponse;
import com.freshstart.model.Checklist;
import com.freshstart.model.OnboardingGuide;
import com.freshstart.model.Student;
import com.freshstart.repository.ChecklistItemRepository;
import com.freshstart.repository.ChecklistRepository;
import com.freshstart.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChecklistServiceTest {

    @Mock private ChecklistRepository checklistRepository;
    @Mock private ChecklistItemRepository checklistItemRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private OnboardingGuideService onboardingGuideService;

    @InjectMocks
    private ChecklistService checklistService;

    @Test
    void createChecklist_clonesDefaultTasksFromOnboardingGuide() {
        Student student = new Student();
        student.setUserId(1L);

        OnboardingGuide guide = new OnboardingGuide();
        guide.setGuideId(10L);
        guide.setDefaultTasks(List.of("Pay tuition", "Submit medical form"));

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(onboardingGuideService.findEntityById(10L)).thenReturn(guide);
        when(checklistRepository.save(any(Checklist.class))).thenAnswer(inv -> {
            Checklist c = inv.getArgument(0);
            c.setChecklistId(100L);
            return c;
        });

        ChecklistResponse response = checklistService.createChecklist(
                new ChecklistCreateRequest("Resumption Tasks", 10L, List.of("Buy padlock")),
                1L
        );

        assertEquals(100L, response.checklistId());
        assertEquals(3, response.items().size());
        assertEquals(0.0, response.progressPercentage());
    }
}
