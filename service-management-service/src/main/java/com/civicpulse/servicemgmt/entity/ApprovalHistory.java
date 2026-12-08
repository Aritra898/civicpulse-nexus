package com.civicpulse.servicemgmt.entity;

import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Table(name = "approval_history")
@Immutable
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ApprovalHistory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false) private Long applicationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status")
    private ApplicationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false)
    private ApplicationStatus toStatus;

    @Column(name = "action_by", nullable = false) private String actionBy;
    @Column(name = "action_role", nullable = false) private String actionRole;
    @Column(length = 500) private String comment;

    @CreationTimestamp
    @Column(name = "action_at", updatable = false)
    private LocalDateTime actionAt;

    public ApprovalHistory(Long applicationId, ApplicationStatus from, ApplicationStatus to,
                           String actionBy, String actionRole, String comment) {
        this.applicationId = applicationId;
        this.fromStatus = from;
        this.toStatus = to;
        this.actionBy = actionBy;
        this.actionRole = actionRole;
        this.comment = comment;
    }
}