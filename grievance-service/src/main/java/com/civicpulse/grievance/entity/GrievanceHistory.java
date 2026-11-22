package com.civicpulse.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grievance_history")
public class GrievanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grievance_id", nullable = false)
    private Long grievanceId;

    @Column(nullable = false, length = 30)
    private String action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 20)
    private GrievanceStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", length = 20)
    private GrievanceStatus toStatus;

    @Column(length = 500)
    private String remarks;

    @Column(name = "performed_by", length = 100)
    private String performedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected GrievanceHistory() { }

    public GrievanceHistory(Long grievanceId, String action, GrievanceStatus from,
                            GrievanceStatus to, String remarks, String performedBy) {
        this.grievanceId = grievanceId;
        this.action = action;
        this.fromStatus = from;
        this.toStatus = to;
        this.remarks = remarks;
        this.performedBy = performedBy;
    }

    public Long getId() { return id; }
    public Long getGrievanceId() { return grievanceId; }
    public String getAction() { return action; }
    public GrievanceStatus getFromStatus() { return fromStatus; }
    public GrievanceStatus getToStatus() { return toStatus; }
    public String getRemarks() { return remarks; }
    public String getPerformedBy() { return performedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}