package com.freshstart.controller;

import com.freshstart.dto.request.*;
import com.freshstart.dto.response.*;
import com.freshstart.security.CustomUserDetails;
import com.freshstart.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin Content & Verification", description = "Administrator CRUD and official verification endpoints")
public class AdminContentController {

    private final OnboardingGuideService onboardingGuideService;
    private final CampusLocationService campusLocationService;
    private final AcademicGuideService academicGuideService;
    private final ServiceDirectoryService serviceDirectoryService;
    private final FAQService faqService;

    public AdminContentController(OnboardingGuideService onboardingGuideService,
                                  CampusLocationService campusLocationService,
                                  AcademicGuideService academicGuideService,
                                  ServiceDirectoryService serviceDirectoryService,
                                  FAQService faqService) {
        this.onboardingGuideService = onboardingGuideService;
        this.campusLocationService = campusLocationService;
        this.academicGuideService = academicGuideService;
        this.serviceDirectoryService = serviceDirectoryService;
        this.faqService = faqService;
    }

    // --- Onboarding Guides ---
    @PostMapping("/onboarding-guides")
    @Operation(summary = "Create and verify a new onboarding guide")
    public ResponseEntity<OnboardingGuideResponse> createOnboardingGuide(
            @Valid @RequestBody OnboardingGuideRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(onboardingGuideService.createGuide(request, admin.getUserId()));
    }

    @PutMapping("/onboarding-guides/{id}")
    @Operation(summary = "Update and re-verify an onboarding guide")
    public ResponseEntity<OnboardingGuideResponse> updateOnboardingGuide(
            @PathVariable Long id,
            @Valid @RequestBody OnboardingGuideRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(onboardingGuideService.updateGuide(id, request, admin.getUserId()));
    }

    @PatchMapping("/onboarding-guides/{id}/verify")
    @Operation(summary = "Explicitly verify an onboarding guide")
    public ResponseEntity<OnboardingGuideResponse> verifyOnboardingGuide(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(onboardingGuideService.verifyGuide(id, admin.getUserId()));
    }

    @DeleteMapping("/onboarding-guides/{id}")
    @Operation(summary = "Delete an onboarding guide")
    public ResponseEntity<Void> deleteOnboardingGuide(@PathVariable Long id) {
        onboardingGuideService.deleteGuide(id);
        return ResponseEntity.noContent().build();
    }

    // --- Campus Locations ---
    @PostMapping("/locations")
    @Operation(summary = "Add a verified campus location")
    public ResponseEntity<CampusLocationResponse> createLocation(
            @Valid @RequestBody CampusLocationRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(campusLocationService.createLocation(request, admin.getUserId()));
    }

    @PutMapping("/locations/{id}")
    @Operation(summary = "Update a campus location")
    public ResponseEntity<CampusLocationResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody CampusLocationRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(campusLocationService.updateLocation(id, request, admin.getUserId()));
    }

    @PatchMapping("/locations/{id}/verify")
    @Operation(summary = "Verify a campus location")
    public ResponseEntity<CampusLocationResponse> verifyLocation(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(campusLocationService.verifyLocation(id, admin.getUserId()));
    }

    @DeleteMapping("/locations/{id}")
    @Operation(summary = "Delete a campus location")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        campusLocationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }

    // --- Academic Guides ---
    @PostMapping("/academic-guides")
    @Operation(summary = "Create an academic orientation guide")
    public ResponseEntity<AcademicGuideResponse> createAcademicGuide(
            @Valid @RequestBody AcademicGuideRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(academicGuideService.createGuide(request, admin.getUserId()));
    }

    @PutMapping("/academic-guides/{id}")
    @Operation(summary = "Update an academic orientation guide")
    public ResponseEntity<AcademicGuideResponse> updateAcademicGuide(
            @PathVariable Long id,
            @Valid @RequestBody AcademicGuideRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(academicGuideService.updateGuide(id, request, admin.getUserId()));
    }

    @PatchMapping("/academic-guides/{id}/verify")
    @Operation(summary = "Verify an academic orientation guide")
    public ResponseEntity<AcademicGuideResponse> verifyAcademicGuide(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(academicGuideService.verifyGuide(id, admin.getUserId()));
    }

    @DeleteMapping("/academic-guides/{id}")
    @Operation(summary = "Delete an academic orientation guide")
    public ResponseEntity<Void> deleteAcademicGuide(@PathVariable Long id) {
        academicGuideService.deleteGuide(id);
        return ResponseEntity.noContent().build();
    }

    // --- Service Directory ---
    @PostMapping("/services")
    @Operation(summary = "Add a student support service entry")
    public ResponseEntity<ServiceDirectoryResponse> createService(
            @Valid @RequestBody ServiceDirectoryRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceDirectoryService.createService(request, admin.getUserId()));
    }

    @PutMapping("/services/{id}")
    @Operation(summary = "Update a student support service entry")
    public ResponseEntity<ServiceDirectoryResponse> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceDirectoryRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(serviceDirectoryService.updateService(id, request, admin.getUserId()));
    }

    @PatchMapping("/services/{id}/verify")
    @Operation(summary = "Verify a student support service entry")
    public ResponseEntity<ServiceDirectoryResponse> verifyService(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(serviceDirectoryService.verifyService(id, admin.getUserId()));
    }

    @DeleteMapping("/services/{id}")
    @Operation(summary = "Delete a student support service entry")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        serviceDirectoryService.deleteService(id);
        return ResponseEntity.noContent().build();
    }

    // --- Categories & FAQs ---
    @PostMapping("/categories")
    @Operation(summary = "Create a new FAQ category")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update an FAQ category")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(faqService.updateCategory(id, request));
    }

    @PostMapping("/faqs")
    @Operation(summary = "Create and verify a new FAQ")
    public ResponseEntity<FAQResponse> createFaq(
            @Valid @RequestBody FAQRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(faqService.createFaq(request, admin.getUserId()));
    }

    @PutMapping("/faqs/{id}")
    @Operation(summary = "Update an FAQ")
    public ResponseEntity<FAQResponse> updateFaq(
            @PathVariable Long id,
            @Valid @RequestBody FAQRequest request,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(faqService.updateFaq(id, request, admin.getUserId()));
    }

    @PatchMapping("/faqs/{id}/verify")
    @Operation(summary = "Verify an FAQ")
    public ResponseEntity<FAQResponse> verifyFaq(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin) {
        return ResponseEntity.ok(faqService.verifyFaq(id, admin.getUserId()));
    }

    @DeleteMapping("/faqs/{id}")
    @Operation(summary = "Delete an FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable Long id) {
        faqService.deleteFaq(id);
        return ResponseEntity.noContent().build();
    }
}
