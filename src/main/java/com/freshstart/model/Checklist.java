package com.freshstart.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "checklists")
public class Checklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "checklist_id")
    private Long checklistId;

    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "onboarding_guide_id")
    private OnboardingGuide onboardingGuide;

    @OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChecklistItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDate.now();
    }

    public void addItem(ChecklistItem item) {
        items.add(item);
        item.setChecklist(this);
    }

    public void removeItem(ChecklistItem item) {
        items.remove(item);
        item.setChecklist(null);
    }

    public double calculateProgress() {
        if (items == null || items.isEmpty()) {
            return 0.0;
        }
        long completedCount = items.stream().filter(ChecklistItem::isCompleted).count();
        return Math.round(((double) completedCount / items.size()) * 1000.0) / 10.0;
    }

    public Long getChecklistId() { return checklistId; }
    public void setChecklistId(Long checklistId) { this.checklistId = checklistId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public OnboardingGuide getOnboardingGuide() { return onboardingGuide; }
    public void setOnboardingGuide(OnboardingGuide onboardingGuide) { this.onboardingGuide = onboardingGuide; }

    public List<ChecklistItem> getItems() { return items; }
    public void setItems(List<ChecklistItem> items) { this.items = items; }
}
