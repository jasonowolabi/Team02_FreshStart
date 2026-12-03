package com.freshstart.service;

import com.freshstart.dto.request.OnboardingGuideRequest;
import com.freshstart.dto.response.OnboardingGuideResponse;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.OnboardingGuide;
import com.freshstart.model.enums.OnboardingStage;
import com.freshstart.repository.OnboardingGuideRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OnboardingGuideService {

    private final OnboardingGuideRepository repository;

    public OnboardingGuideService(OnboardingGuideRepository repository) {
        this.repository = repository;
    }

    @Cacheable("onboardingGuides")
    @Transactional(readOnly = true)
    public List<OnboardingGuideResponse> getGuides(OnboardingStage stage) {
        List<OnboardingGuide> guides = (stage != null)
                ? repository.findByStage(stage)
                : repository.findAll();
        return guides.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OnboardingGuideResponse getGuideById(Long id) {
        return toResponse(findEntityById(id));
    }

    @CacheEvict(value = "onboardingGuides", allEntries = true)
    @Transactional
    public OnboardingGuideResponse createGuide(OnboardingGuideRequest request, Long adminId) {
        OnboardingGuide guide = new OnboardingGuide();
        guide.setTitle(request.title());
        guide.setDescription(request.description());
        guide.setStage(request.stage());
        guide.setDefaultTasks(request.defaultTasks() != null ? new ArrayList<>(request.defaultTasks()) : new ArrayList<>());
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "onboardingGuides", allEntries = true)
    @Transactional
    public OnboardingGuideResponse updateGuide(Long id, OnboardingGuideRequest request, Long adminId) {
        OnboardingGuide guide = findEntityById(id);
        guide.setTitle(request.title());
        guide.setDescription(request.description());
        guide.setStage(request.stage());
        if (request.defaultTasks() != null) {
            guide.setDefaultTasks(new ArrayList<>(request.defaultTasks()));
        }
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "onboardingGuides", allEntries = true)
    @Transactional
    public OnboardingGuideResponse verifyGuide(Long id, Long adminId) {
        OnboardingGuide guide = findEntityById(id);
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "onboardingGuides", allEntries = true)
    @Transactional
    public void deleteGuide(Long id) {
        OnboardingGuide guide = findEntityById(id);
        repository.delete(guide);
    }

    public OnboardingGuide findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OnboardingGuide not found with id: " + id));
    }

    private OnboardingGuideResponse toResponse(OnboardingGuide guide) {
        return new OnboardingGuideResponse(
                guide.getGuideId(),
                guide.getTitle(),
                guide.getDescription(),
                guide.getStage(),
                guide.getDefaultTasks(),
                guide.isVerified(),
                guide.getVerifiedAt(),
                guide.getLastUpdated()
        );
    }
}
