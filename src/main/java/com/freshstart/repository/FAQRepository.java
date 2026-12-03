package com.freshstart.repository;

import com.freshstart.model.FAQ;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FAQRepository extends JpaRepository<FAQ, Long> {
    @Query("""
        SELECT DISTINCT f FROM FAQ f
        LEFT JOIN f.tags t
        WHERE (:categoryId IS NULL OR f.category.categoryId = :categoryId)
          AND (:tag IS NULL OR LOWER(t) = LOWER(:tag))
          AND (:query IS NULL OR LOWER(f.question) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(f.answer) LIKE LOWER(CONCAT('%', :query, '%')))
    """)
    Page<FAQ> searchFaqs(@Param("categoryId") Long categoryId,
                         @Param("tag") String tag,
                         @Param("query") String query,
                         Pageable pageable);
}
