package com.freshstart.repository;

import com.freshstart.model.AcademicGuide;
import com.freshstart.model.enums.GuideType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AcademicGuideRepository extends JpaRepository<AcademicGuide, Long> {
    @Query("""
        SELECT g FROM AcademicGuide g
        WHERE (:guideType IS NULL OR g.guideType = :guideType)
          AND (:query IS NULL OR LOWER(g.title) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(g.description) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(g.content) LIKE LOWER(CONCAT('%', :query, '%')))
    """)
    Page<AcademicGuide> searchGuides(@Param("guideType") GuideType guideType,
                                     @Param("query") String query,
                                     Pageable pageable);
}
