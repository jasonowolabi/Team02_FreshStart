package com.freshstart.controller;

import com.freshstart.dto.response.ServiceDirectoryResponse;
import com.freshstart.service.ServiceDirectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "Support & Services Directory", description = "Verified student support offices, emails, phones, and locations")
public class ServiceDirectoryController {

    private final ServiceDirectoryService service;

    public ServiceDirectoryController(ServiceDirectoryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search student support services directory")
    public ResponseEntity<Page<ServiceDirectoryResponse>> searchServices(
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "serviceName") Pageable pageable) {
        return ResponseEntity.ok(service.searchServices(query, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student service entry details by ID")
    public ResponseEntity<ServiceDirectoryResponse> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getServiceById(id));
    }
}
