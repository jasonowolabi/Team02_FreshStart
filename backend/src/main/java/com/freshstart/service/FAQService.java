package com.freshstart.service;

import com.freshstart.dto.request.CategoryRequest;
import com.freshstart.dto.request.FAQRequest;
import com.freshstart.dto.response.CategoryResponse;
import com.freshstart.dto.response.FAQResponse;
import com.freshstart.exception.DuplicateResourceException;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.Category;
import com.freshstart.model.FAQ;
import com.freshstart.repository.CategoryRepository;
import com.freshstart.repository.FAQRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FAQService {

    private final FAQRepository faqRepository;
    private final CategoryRepository categoryRepository;

    public FAQService(FAQRepository faqRepository, CategoryRepository categoryRepository) {
        this.faqRepository = faqRepository;
        this.categoryRepository = categoryRepository;
    }

    // --- Categories ---
    @Cacheable("categories")
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getCategoryId(), c.getCategoryName(), c.getDescription()))
                .toList();
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByCategoryNameIgnoreCase(request.categoryName().trim())) {
            throw new DuplicateResourceException("Category already exists: " + request.categoryName());
        }
        Category category = new Category();
        category.setCategoryName(request.categoryName().trim());
        category.setDescription(request.description());
        Category saved = categoryRepository.save(category);
        return new CategoryResponse(saved.getCategoryId(), saved.getCategoryName(), saved.getDescription());
    }

    @CacheEvict(value = {"categories", "faqs"}, allEntries = true)
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        category.setCategoryName(request.categoryName().trim());
        category.setDescription(request.description());
        Category saved = categoryRepository.save(category);
        return new CategoryResponse(saved.getCategoryId(), saved.getCategoryName(), saved.getDescription());
    }

    // --- FAQs ---
    @Cacheable("faqs")
    @Transactional(readOnly = true)
    public Page<FAQResponse> searchFaqs(Long categoryId, String tag, String query, Pageable pageable) {
        String sanitizedTag = (tag != null && !tag.isBlank()) ? tag.trim() : null;
        String sanitizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return faqRepository.searchFaqs(categoryId, sanitizedTag, sanitizedQuery, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public FAQResponse getFaqById(Long id) {
        return toResponse(findFaqById(id));
    }

    @CacheEvict(value = "faqs", allEntries = true)
    @Transactional
    public FAQResponse createFaq(FAQRequest request, Long adminId) {
        FAQ faq = new FAQ();
        faq.setQuestion(request.question());
        faq.setAnswer(request.answer());
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));
            faq.setCategory(category);
        }
        faq.setTags(normalizeTags(request.tags()));
        faq.markVerified(adminId);
        return toResponse(faqRepository.save(faq));
    }

    @CacheEvict(value = "faqs", allEntries = true)
    @Transactional
    public FAQResponse updateFaq(Long id, FAQRequest request, Long adminId) {
        FAQ faq = findFaqById(id);
        faq.setQuestion(request.question());
        faq.setAnswer(request.answer());
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));
            faq.setCategory(category);
        } else {
            faq.setCategory(null);
        }
        if (request.tags() != null) {
            faq.setTags(normalizeTags(request.tags()));
        }
        faq.markVerified(adminId);
        return toResponse(faqRepository.save(faq));
    }

    @CacheEvict(value = "faqs", allEntries = true)
    @Transactional
    public FAQResponse verifyFaq(Long id, Long adminId) {
        FAQ faq = findFaqById(id);
        faq.markVerified(adminId);
        return toResponse(faqRepository.save(faq));
    }

    @CacheEvict(value = "faqs", allEntries = true)
    @Transactional
    public void deleteFaq(Long id) {
        faqRepository.delete(findFaqById(id));
    }

    private FAQ findFaqById(Long id) {
        return faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ not found with id: " + id));
    }

    private Set<String> normalizeTags(Set<String> tags) {
        if (tags == null) return new HashSet<>();
        return tags.stream()
                .filter(t -> t != null && !t.isBlank())
                .map(t -> t.trim().toLowerCase())
                .collect(Collectors.toSet());
    }

    private FAQResponse toResponse(FAQ faq) {
        return new FAQResponse(
                faq.getFaqId(),
                faq.getQuestion(),
                faq.getAnswer(),
                faq.getCategory() != null ? faq.getCategory().getCategoryId() : null,
                faq.getCategory() != null ? faq.getCategory().getCategoryName() : null,
                faq.getTags(),
                faq.isVerified(),
                faq.getLastUpdated()
        );
    }
}
