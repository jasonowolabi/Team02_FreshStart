package com.freshstart.controller;

import com.freshstart.dto.response.AcademicGuideResponse;
import com.freshstart.model.enums.GuideType;
import com.freshstart.service.AcademicGuideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/academic-guides")
@Tag(name = "Academic Orientation", description = "Grading systems, course registration, etiquette, and calendar guides")
public class AcademicGuideController {

    private final AcademicGuideService service;

    public AcademicGuideController(AcademicGuideService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search academic orientation guides by guideType or keyword")
    public ResponseEntity<Page<AcademicGuideResponse>> searchGuides(
            @RequestParam(required = false) GuideType guideType,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return ResponseEntity.ok(service.searchGuides(guideType, query, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full academic orientation guide by ID")
    public ResponseEntity<AcademicGuideResponse> getGuideById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getGuideById(id));
    }
}
