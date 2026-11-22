package com.civicpulse.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grievances")
public class Grievance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grievance_number", nullable = false, unique = true, length = 20)
    private String grievanceNumber;

    @Column(name = "citizen_id", nullable = false)
    private Long citizenId;
    @Column(name = "citizen_code", length = 20)
    private String citizenCode;
    @Column(name = "citizen_name", length = 100)
    private String citizenName;
    @Column(name = "ward_number")
    private Integer wardNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GrievanceCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Severity severity;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Department department;

    @Column(name = "assigned_officer", length = 100)
    private String assignedOfficer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GrievanceStatus status;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel = 0;

    @Column(name = "sla_hours", nullable = false)
    private int slaHours;

    @Column(name = "sla_due_at", nullable = false)
    private LocalDateTime slaDueAt;

    @Column(name = "sla_breached", nullable = false)
    private boolean slaBreached = false;

    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGrievanceNumber() { return grievanceNumber; }
    public void setGrievanceNumber(String v) { this.grievanceNumber = v; }
    public Long getCitizenId() { return citizenId; }
    public void setCitizenId(Long v) { this.citizenId = v; }
    public String getCitizenCode() { return citizenCode; }
    public void setCitizenCode(String v) { this.citizenCode = v; }
    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String v) { this.citizenName = v; }
    public Integer getWardNumber() { return wardNumber; }
    public void setWardNumber(Integer v) { this.wardNumber = v; }
    public GrievanceCategory getCategory() { return category; }
    public void setCategory(GrievanceCategory v) { this.category = v; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity v) { this.severity = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { this.title = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public String getLocation() { return location; }
    public void setLocation(String v) { this.location = v; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department v) { this.department = v; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(String v) { this.assignedOfficer = v; }
    public GrievanceStatus getStatus() { return status; }
    public void setStatus(GrievanceStatus v) { this.status = v; }
    public int getEscalationLevel() { return escalationLevel; }
    public void setEscalationLevel(int v) { this.escalationLevel = v; }
    public int getSlaHours() { return slaHours; }
    public void setSlaHours(int v) { this.slaHours = v; }
    public LocalDateTime getSlaDueAt() { return slaDueAt; }
    public void setSlaDueAt(LocalDateTime v) { this.slaDueAt = v; }
    public boolean isSlaBreached() { return slaBreached; }
    public void setSlaBreached(boolean v) { this.slaBreached = v; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String v) { this.resolutionNotes = v; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime v) { this.resolvedAt = v; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime v) { this.closedAt = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}