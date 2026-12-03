package com.freshstart.controller;

import com.freshstart.dto.response.OnboardingGuideResponse;
import com.freshstart.model.enums.OnboardingStage;
import com.freshstart.service.OnboardingGuideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/onboarding-guides")
@Tag(name = "Onboarding Guides", description = "Stage-based pre-resumption and orientation guides")
public class OnboardingController {

    private final OnboardingGuideService service;

    public OnboardingController(OnboardingGuideService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List onboarding guides, optionally filtered by onboarding stage")
    public ResponseEntity<List<OnboardingGuideResponse>> getGuides(
            @RequestParam(required = false) OnboardingStage stage) {
        return ResponseEntity.ok(service.getGuides(stage));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific onboarding guide by ID")
    public ResponseEntity<OnboardingGuideResponse> getGuideById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getGuideById(id));
    }
}
