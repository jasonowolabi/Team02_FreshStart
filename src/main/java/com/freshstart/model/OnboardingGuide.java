package com.freshstart.model;

import com.freshstart.model.enums.OnboardingStage;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "onboarding_guides")
public class OnboardingGuide extends VerifiableContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guide_id")
    private Long guideId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 50)
    private OnboardingStage stage;

    @ElementCollection
    @CollectionTable(name = "onboarding_guide_default_tasks", joinColumns = @JoinColumn(name = "guide_id"))
    @Column(name = "task_description", length = 300)
    private List<String> defaultTasks = new ArrayList<>();

    public Long getGuideId() { return guideId; }
    public void setGuideId(Long guideId) { this.guideId = guideId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public OnboardingStage getStage() { return stage; }
    public void setStage(OnboardingStage stage) { this.stage = stage; }

    public List<String> getDefaultTasks() { return defaultTasks; }
    public void setDefaultTasks(List<String> defaultTasks) { this.defaultTasks = defaultTasks; }
}
