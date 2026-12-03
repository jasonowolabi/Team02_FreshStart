package com.freshstart.controller;

import com.freshstart.dto.request.ChecklistCreateRequest;
import com.freshstart.dto.request.ChecklistItemRequest;
import com.freshstart.dto.response.ChecklistResponse;
import com.freshstart.security.CustomUserDetails;
import com.freshstart.service.ChecklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/checklists")
@Tag(name = "Pre-Resumption Checklists", description = "Student preparation checklists and progress tracking")
public class ChecklistController {

    private final ChecklistService checklistService;

    public ChecklistController(ChecklistService checklistService) {
        this.checklistService = checklistService;
    }

    @GetMapping
    @Operation(summary = "Get all checklists owned by the authenticated student")
    public ResponseEntity<List<ChecklistResponse>> getMyChecklists(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(checklistService.getStudentChecklists(currentUser.getUserId()));
    }

    @GetMapping("/{checklistId}")
    @Operation(summary = "Get a specific checklist with progress percentage")
    public ResponseEntity<ChecklistResponse> getChecklist(
            @PathVariable Long checklistId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(checklistService.getChecklist(checklistId, currentUser.getUserId()));
    }

    @PostMapping
    @Operation(summary = "Create a new checklist (optionally cloned from an OnboardingGuide)")
    public ResponseEntity<ChecklistResponse> createChecklist(
            @Valid @RequestBody ChecklistCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(checklistService.createChecklist(request, currentUser.getUserId()));
    }

    @PostMapping("/{checklistId}/items")
    @Operation(summary = "Add a custom task item to a checklist")
    public ResponseEntity<ChecklistResponse> addItem(
            @PathVariable Long checklistId,
            @Valid @RequestBody ChecklistItemRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(checklistService.addItem(checklistId, request, currentUser.getUserId()));
    }

    @PatchMapping("/{checklistId}/items/{itemId}")
    @Operation(summary = "Mark a checklist item as completed or incomplete")
    public ResponseEntity<ChecklistResponse> toggleItem(
            @PathVariable Long checklistId,
            @PathVariable Long itemId,
            @RequestParam boolean completed,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(
                checklistService.toggleItemCompletion(checklistId, itemId, completed, currentUser.getUserId()));
    }

    @DeleteMapping("/{checklistId}/items/{itemId}")
    @Operation(summary = "Remove an item from a checklist")
    public ResponseEntity<ChecklistResponse> removeItem(
            @PathVariable Long checklistId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(checklistService.removeItem(checklistId, itemId, currentUser.getUserId()));
    }

    @DeleteMapping("/{checklistId}")
    @Operation(summary = "Delete a checklist")
    public ResponseEntity<Void> deleteChecklist(
            @PathVariable Long checklistId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        checklistService.deleteChecklist(checklistId, currentUser.getUserId());
        return ResponseEntity.noContent().build();
    }
}
