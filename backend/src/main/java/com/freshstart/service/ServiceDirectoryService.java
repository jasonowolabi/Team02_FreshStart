package com.freshstart.service;

import com.freshstart.dto.request.ServiceDirectoryRequest;
import com.freshstart.dto.response.ServiceDirectoryResponse;
import com.freshstart.exception.ResourceNotFoundException;
import com.freshstart.model.ServiceDirectory;
import com.freshstart.repository.ServiceDirectoryRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceDirectoryService {

    private final ServiceDirectoryRepository repository;

    public ServiceDirectoryService(ServiceDirectoryRepository repository) {
        this.repository = repository;
    }

    @Cacheable("serviceDirectory")
    @Transactional(readOnly = true)
    public Page<ServiceDirectoryResponse> searchServices(String query, Pageable pageable) {
        String sanitizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return repository.searchServices(sanitizedQuery, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ServiceDirectoryResponse getServiceById(Long id) {
        return toResponse(findEntityById(id));
    }

    @CacheEvict(value = "serviceDirectory", allEntries = true)
    @Transactional
    public ServiceDirectoryResponse createService(ServiceDirectoryRequest request, Long adminId) {
        ServiceDirectory entry = new ServiceDirectory();
        entry.setServiceName(request.serviceName());
        entry.setDescription(request.description());
        entry.setContactEmail(request.contactEmail());
        entry.setContactPhone(request.contactPhone());
        entry.setOfficeLocation(request.officeLocation());
        entry.markVerified(adminId);
        return toResponse(repository.save(entry));
    }

    @CacheEvict(value = "serviceDirectory", allEntries = true)
    @Transactional
    public ServiceDirectoryResponse updateService(Long id, ServiceDirectoryRequest request, Long adminId) {
        ServiceDirectory entry = findEntityById(id);
        entry.setServiceName(request.serviceName());
        entry.setDescription(request.description());
        entry.setContactEmail(request.contactEmail());
        entry.setContactPhone(request.contactPhone());
        entry.setOfficeLocation(request.officeLocation());
        entry.markVerified(adminId);
        return toResponse(repository.save(entry));
    }

    @CacheEvict(value = "serviceDirectory", allEntries = true)
    @Transactional
    public ServiceDirectoryResponse verifyService(Long id, Long adminId) {
        ServiceDirectory entry = findEntityById(id);
        entry.markVerified(adminId);
        return toResponse(repository.save(entry));
    }

    @CacheEvict(value = "serviceDirectory", allEntries = true)
    @Transactional
    public void deleteService(Long id) {
        repository.delete(findEntityById(id));
    }

    private ServiceDirectory findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceDirectory entry not found with id: " + id));
    }

    private ServiceDirectoryResponse toResponse(ServiceDirectory entry) {
        return new ServiceDirectoryResponse(
                entry.getServiceId(),
                entry.getServiceName(),
                entry.getDescription(),
                entry.getContactEmail(),
                entry.getContactPhone(),
                entry.getOfficeLocation(),
                entry.isVerified(),
                entry.getLastUpdated()
        );
    }
}
