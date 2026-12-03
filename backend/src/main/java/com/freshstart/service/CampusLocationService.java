package com.freshstart.service;

import com.freshstart.dto.request.CampusLocationRequest;
import com.freshstart.dto.response.CampusLocationResponse;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.CampusLocation;
import com.freshstart.model.enums.BuildingType;
import com.freshstart.repository.CampusLocationRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CampusLocationService {

    private final CampusLocationRepository repository;

    public CampusLocationService(CampusLocationRepository repository) {
        this.repository = repository;
    }

    @Cacheable("campusLocations")
    @Transactional(readOnly = true)
    public Page<CampusLocationResponse> searchLocations(BuildingType buildingType, String query, Pageable pageable) {
        String sanitizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return repository.searchLocations(buildingType, sanitizedQuery, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CampusLocationResponse getLocationById(Long id) {
        return toResponse(findEntityById(id));
    }

    @CacheEvict(value = "campusLocations", allEntries = true)
    @Transactional
    public CampusLocationResponse createLocation(CampusLocationRequest request, Long adminId) {
        CampusLocation location = new CampusLocation();
        location.setLocationName(request.locationName());
        location.setDescription(request.description());
        location.setBuildingType(request.buildingType());
        location.setMapCoordinates(request.mapCoordinates());
        location.markVerified(adminId);
        return toResponse(repository.save(location));
    }

    @CacheEvict(value = "campusLocations", allEntries = true)
    @Transactional
    public CampusLocationResponse updateLocation(Long id, CampusLocationRequest request, Long adminId) {
        CampusLocation location = findEntityById(id);
        location.setLocationName(request.locationName());
        location.setDescription(request.description());
        location.setBuildingType(request.buildingType());
        location.setMapCoordinates(request.mapCoordinates());
        location.markVerified(adminId);
        return toResponse(repository.save(location));
    }

    @CacheEvict(value = "campusLocations", allEntries = true)
    @Transactional
    public CampusLocationResponse verifyLocation(Long id, Long adminId) {
        CampusLocation location = findEntityById(id);
        location.markVerified(adminId);
        return toResponse(repository.save(location));
    }

    @CacheEvict(value = "campusLocations", allEntries = true)
    @Transactional
    public void deleteLocation(Long id) {
        repository.delete(findEntityById(id));
    }

    private CampusLocation findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CampusLocation not found with id: " + id));
    }

    private CampusLocationResponse toResponse(CampusLocation loc) {
        return new CampusLocationResponse(
                loc.getLocationId(),
                loc.getLocationName(),
                loc.getDescription(),
                loc.getBuildingType(),
                loc.getMapCoordinates(),
                loc.isVerified(),
                loc.getLastUpdated()
        );
    }
}
