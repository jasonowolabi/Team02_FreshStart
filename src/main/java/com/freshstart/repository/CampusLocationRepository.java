package com.freshstart.repository;

import com.freshstart.model.CampusLocation;
import com.freshstart.model.enums.BuildingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CampusLocationRepository extends JpaRepository<CampusLocation, Long> {
    Page<CampusLocation> findByBuildingType(BuildingType buildingType, Pageable pageable);

    @Query("""
        SELECT l FROM CampusLocation l
        WHERE (:buildingType IS NULL OR l.buildingType = :buildingType)
          AND (:query IS NULL OR LOWER(l.locationName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(l.description) LIKE LOWER(CONCAT('%', :query, '%')))
    """)
    Page<CampusLocation> searchLocations(@Param("buildingType") BuildingType buildingType,
                                           @Param("query") String query,
                                           Pageable pageable);
}
