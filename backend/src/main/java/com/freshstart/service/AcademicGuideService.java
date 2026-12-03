package com.freshstart.service;

import com.freshstart.dto.request.AcademicGuideRequest;
import com.freshstart.dto.response.AcademicGuideResponse;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.AcademicGuide;
import com.freshstart.model.enums.GuideType;
import com.freshstart.repository.AcademicGuideRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicGuideService {

    private final AcademicGuideRepository repository;

    public AcademicGuideService(AcademicGuideRepository repository) {
        this.repository = repository;
    }

    @Cacheable("academicGuides")
    @Transactional(readOnly = true)
    public Page<AcademicGuideResponse> searchGuides(GuideType guideType, String query, Pageable pageable) {
        String sanitizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return repository.searchGuides(guideType, sanitizedQuery, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AcademicGuideResponse getGuideById(Long id) {
        return toResponse(findEntityById(id));
    }

    @CacheEvict(value = "academicGuides", allEntries = true)
    @Transactional
    public AcademicGuideResponse createGuide(AcademicGuideRequest request, Long adminId) {
        AcademicGuide guide = new AcademicGuide();
        guide.setTitle(request.title());
        guide.setDescription(request.description());
        guide.setGuideType(request.guideType());
        guide.setContent(request.content());
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "academicGuides", allEntries = true)
    @Transactional
    public AcademicGuideResponse updateGuide(Long id, AcademicGuideRequest request, Long adminId) {
        AcademicGuide guide = findEntityById(id);
        guide.setTitle(request.title());
        guide.setDescription(request.description());
        guide.setGuideType(request.guideType());
        guide.setContent(request.content());
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "academicGuides", allEntries = true)
    @Transactional
    public AcademicGuideResponse verifyGuide(Long id, Long adminId) {
        AcademicGuide guide = findEntityById(id);
        guide.markVerified(adminId);
        return toResponse(repository.save(guide));
    }

    @CacheEvict(value = "academicGuides", allEntries = true)
    @Transactional
    public void deleteGuide(Long id) {
        repository.delete(findEntityById(id));
    }

    private AcademicGuide findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AcademicGuide not found with id: " + id));
    }

    private AcademicGuideResponse toResponse(AcademicGuide guide) {
        return new AcademicGuideResponse(
                guide.getGuideId(),
                guide.getTitle(),
                guide.getDescription(),
                guide.getGuideType(),
                guide.getContent(),
                guide.isVerified(),
                guide.getLastUpdated()
        );
    }
}
