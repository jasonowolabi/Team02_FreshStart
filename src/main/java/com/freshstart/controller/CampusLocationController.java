package com.freshstart.controller;

import com.freshstart.dto.response.CampusLocationResponse;
import com.freshstart.model.enums.BuildingType;
import com.freshstart.service.CampusLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/locations")
@Tag(name = "Campus Navigation", description = "Campus map coordinates, building types, and location search")
public class CampusLocationController {

    private final CampusLocationService service;

    public CampusLocationController(CampusLocationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search campus locations by building type or keyword")
    public ResponseEntity<Page<CampusLocationResponse>> searchLocations(
            @RequestParam(required = false) BuildingType buildingType,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "locationName") Pageable pageable) {
        return ResponseEntity.ok(service.searchLocations(buildingType, query, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get campus location details and coordinates by ID")
    public ResponseEntity<CampusLocationResponse> getLocationById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getLocationById(id));
    }
}
