package com.freshstart.repository;

import com.freshstart.model.ServiceDirectory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceDirectoryRepository extends JpaRepository<ServiceDirectory, Long> {
    @Query("""
        SELECT s FROM ServiceDirectory s
        WHERE (:query IS NULL OR LOWER(s.serviceName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(s.officeLocation) LIKE LOWER(CONCAT('%', :query, '%')))
    """)
    Page<ServiceDirectory> searchServices(@Param("query") String query, Pageable pageable);
}
