package com.freshstart.controller;

import com.freshstart.dto.response.CategoryResponse;
import com.freshstart.dto.response.FAQResponse;
import com.freshstart.service.FAQService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Search & FAQ Engine", description = "Tagged and categorized frequently asked questions")
public class FAQController {

    private final FAQService faqService;

    public FAQController(FAQService faqService) {
        this.faqService = faqService;
    }

    @GetMapping("/categories")
    @Operation(summary = "List all FAQ categories")
    public ResponseEntity<List<CategoryResponse>> getCategories() {
        return ResponseEntity.ok(faqService.getAllCategories());
    }

    @GetMapping("/faqs")
    @Operation(summary = "Search FAQs by categoryId, tag, or keyword")
    public ResponseEntity<Page<FAQResponse>> searchFaqs(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "faqId") Pageable pageable) {
        return ResponseEntity.ok(faqService.searchFaqs(categoryId, tag, query, pageable));
    }

    @GetMapping("/faqs/{id}")
    @Operation(summary = "Get a specific FAQ answer by ID")
    public ResponseEntity<FAQResponse> getFaqById(@PathVariable Long id) {
        return ResponseEntity.ok(faqService.getFaqById(id));
    }
}
