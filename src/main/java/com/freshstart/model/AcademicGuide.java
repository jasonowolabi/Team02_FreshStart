package com.freshstart.model;

import com.freshstart.model.enums.GuideType;
import jakarta.persistence.*;

@Entity
@Table(name = "academic_guides")
public class AcademicGuide extends VerifiableContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guide_id")
    private Long guideId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "guide_type", nullable = false, length = 50)
    private GuideType guideType;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    public Long getGuideId() { return guideId; }
    public void setGuideId(Long guideId) { this.guideId = guideId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public GuideType getGuideType() { return guideType; }
    public void setGuideType(GuideType guideType) { this.guideType = guideType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
