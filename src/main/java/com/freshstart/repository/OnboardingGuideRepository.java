package com.freshstart.repository;

import com.freshstart.model.OnboardingGuide;
import com.freshstart.model.enums.OnboardingStage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OnboardingGuideRepository extends JpaRepository<OnboardingGuide, Long> {
    List<OnboardingGuide> findByStage(OnboardingStage stage);
    List<OnboardingGuide> findByVerifiedTrue();
}
