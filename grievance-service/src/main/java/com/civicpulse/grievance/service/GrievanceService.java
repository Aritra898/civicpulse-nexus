package com.civicpulse.grievance.service;

import com.civicpulse.grievance.client.CitizenClient;
import com.civicpulse.grievance.client.CitizenInfo;
import com.civicpulse.grievance.dto.*;
import com.civicpulse.grievance.entity.*;
import com.civicpulse.grievance.exception.BusinessRuleException;
import com.civicpulse.grievance.exception.ResourceNotFoundException;
import com.civicpulse.grievance.repository.GrievanceHistoryRepository;
import com.civicpulse.grievance.repository.GrievanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class GrievanceService {

    private static final Logger log = LoggerFactory.getLogger(GrievanceService.class);
    private static final List<GrievanceStatus> OPEN =
            List.of(GrievanceStatus.REGISTERED, GrievanceStatus.ASSIGNED, GrievanceStatus.IN_PROGRESS);
    private static final List<GrievanceStatus> DONE =
            List.of(GrievanceStatus.RESOLVED, GrievanceStatus.CLOSED);

    private final GrievanceRepository repo;
    private final GrievanceHistoryRepository historyRepo;
    private final CitizenClient citizenClient;
    private final int extensionHours;
    private final int maxLevel;

    public GrievanceService(GrievanceRepository repo,
                            GrievanceHistoryRepository historyRepo,
                            CitizenClient citizenClient,
                            @Value("${civic.escalation.extension-hours:24}") int extensionHours,
                            @Value("${civic.escalation.max-level:3}") int maxLevel) {
        this.repo = repo;
        this.historyRepo = historyRepo;
        this.citizenClient = citizenClient;
        this.extensionHours = extensionHours;
        this.maxLevel = maxLevel;
    }

    // ===== 1. REGISTRATION + AUTO ASSIGNMENT TO DEPARTMENT =====
    @Transactional
    public GrievanceResponse register(GrievanceRequest req) {
        CitizenInfo citizen = citizenClient.getCitizen(req.citizenId());

        Grievance g = new Grievance();
        g.setCitizenId(citizen.id());
        g.setCitizenCode(citizen.citizenCode());
        g.setCitizenName(citizen.fullName());
        g.setWardNumber(citizen.wardNumber());
        g.setCategory(req.category());
        g.setSeverity(req.severity());
        g.setTitle(req.title().trim());
        g.setDescription(req.description().trim());
        g.setLocation(req.location());

        g.setDepartment(req.category().getDepartment());
        g.setStatus(GrievanceStatus.REGISTERED);

        int hours = SlaPolicy.slaHours(req.category(), req.severity());
        g.setSlaHours(hours);
        g.setSlaDueAt(SlaPolicy.dueAt(LocalDateTime.now(), hours));

        g.setGrievanceNumber("TMP-" + UUID.randomUUID().toString().substring(0, 8));
        Grievance saved = repo.save(g);
        saved.setGrievanceNumber(String.format("GRV-%d-%06d", Year.now().getValue(), saved.getId()));

        addHistory(saved, "REGISTERED", null, GrievanceStatus.REGISTERED,
                "Auto-routed to " + saved.getDepartment().getDisplayName()
                        + ", SLA " + hours + "h", "citizen:" + citizen.citizenCode());
        log.info("Grievance {} registered for {}", saved.getGrievanceNumber(), citizen.fullName());
        return GrievanceResponse.from(saved);
    }

    // ===== 2. READ =====
    @Transactional(readOnly = true)
    public GrievanceResponse getById(Long id) {
        return GrievanceResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public GrievanceResponse getByNumber(String number) {
        return repo.findByGrievanceNumber(number).map(GrievanceResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Grievance not found: " + number));
    }

    @Transactional(readOnly = true)
    public List<GrievanceResponse> list(GrievanceStatus status, Department department,
                                        Integer ward, Long citizenId) {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .filter(g -> status == null || g.getStatus() == status)
                .filter(g -> department == null || g.getDepartment() == department)
                .filter(g -> ward == null || ward.equals(g.getWardNumber()))
                .filter(g -> citizenId == null || citizenId.equals(g.getCitizenId()))
                .map(GrievanceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(Long id) {
        find(id);
        return historyRepo.findByGrievanceIdOrderByCreatedAtAsc(id).stream()
                .map(HistoryResponse::from).toList();
    }

    // ===== 3. ASSIGNMENT WORKFLOW =====
    @Transactional
    public GrievanceResponse assign(Long id, AssignRequest req) {
        Grievance g = find(id);
        if (g.getStatus() != GrievanceStatus.REGISTERED && g.getStatus() != GrievanceStatus.ASSIGNED) {
            throw new BusinessRuleException(
                    "Only REGISTERED or ASSIGNED grievances can be (re)assigned. Current: " + g.getStatus());
        }
        GrievanceStatus from = g.getStatus();
        if (req.department() != null && req.department() != g.getDepartment()) {
            g.setDepartment(req.department());
        }
        g.setAssignedOfficer(req.officerName().trim());
        g.setStatus(GrievanceStatus.ASSIGNED);

        addHistory(g, "ASSIGNED", from, GrievanceStatus.ASSIGNED,
                "Assigned to " + g.getAssignedOfficer() + " (" + g.getDepartment().getDisplayName() + ")"
                        + (req.remarks() == null ? "" : " - " + req.remarks()), "admin");
        return GrievanceResponse.from(g);
    }

    // ===== 4. STATUS WORKFLOW + RESOLUTION VALIDATION =====
    @Transactional
    public GrievanceResponse updateStatus(Long id, StatusUpdateRequest req) {
        Grievance g = find(id);
        GrievanceStatus from = g.getStatus();
        GrievanceStatus to = req.status();

        if (!from.canMoveTo(to)) {
            throw new BusinessRuleException("Invalid transition " + from + " -> " + to
                    + ". Allowed: " + from.allowedNext());
        }
        if (to == GrievanceStatus.ASSIGNED) {
            throw new BusinessRuleException("Use POST /api/grievances/{id}/assign to assign an officer");
        }
        LocalDateTime now = LocalDateTime.now();

        if (to == GrievanceStatus.RESOLVED) {
            String notes = req.resolutionNotes();
            if (notes == null || notes.trim().length() < 10) {
                throw new BusinessRuleException("Resolution notes (min 10 characters) are required to resolve");
            }
            g.setResolutionNotes(notes.trim());
            g.setResolvedAt(now);
            if (now.isAfter(g.getSlaDueAt())) {
                g.setSlaBreached(true);
            }
        }
        if (to == GrievanceStatus.REJECTED && (req.remarks() == null || req.remarks().isBlank())) {
            throw new BusinessRuleException("Remarks (reason) are required to reject a grievance");
        }
        if (to == GrievanceStatus.CLOSED) {
            g.setClosedAt(now);
        }
        if (from == GrievanceStatus.RESOLVED && to == GrievanceStatus.IN_PROGRESS) {
            g.setResolvedAt(null);
        }

        g.setStatus(to);
        addHistory(g, "STATUS_CHANGED", from, to, req.remarks(),
                req.performedBy() == null ? "officer" : req.performedBy());
        return GrievanceResponse.from(g);
    }

    // ===== 5. ESCALATION =====
    @Transactional
    public GrievanceResponse escalate(Long id, String reason) {
        Grievance g = find(id);
        doEscalate(g, reason == null || reason.isBlank() ? "Manual escalation" : reason, "admin");
        return GrievanceResponse.from(g);
    }

    @Transactional
    public int escalateOverdue() {
        List<Grievance> overdue = repo.findByStatusInAndSlaDueAtBefore(OPEN, LocalDateTime.now());
        int count = 0;
        for (Grievance g : overdue) {
            if (g.getEscalationLevel() < maxLevel) {
                doEscalate(g, "SLA breached - auto escalation", "system:sla-monitor");
                count++;
            } else {
                g.setSlaBreached(true);
            }
        }
        return count;
    }

    private void doEscalate(Grievance g, String reason, String by) {
        if (!g.getStatus().isOpen()) {
            throw new BusinessRuleException("Only open grievances can be escalated. Current: " + g.getStatus());
        }
        if (g.getEscalationLevel() >= maxLevel) {
            throw new BusinessRuleException("Already at highest escalation level (" + maxLevel + ")");
        }
        int oldLevel = g.getEscalationLevel();
        g.setEscalationLevel(oldLevel + 1);
        g.setSlaBreached(true);
        g.setSlaDueAt(LocalDateTime.now().plusHours(extensionHours));
        addHistory(g, "ESCALATED", g.getStatus(), g.getStatus(),
                reason + ": " + SlaPolicy.levelName(oldLevel) + " -> " + SlaPolicy.levelName(oldLevel + 1), by);
        log.warn("Grievance {} escalated to level {}", g.getGrievanceNumber(), g.getEscalationLevel());
    }

    @Transactional
    public GrievanceResponse simulateBreach(Long id) {
        Grievance g = find(id);
        g.setSlaDueAt(LocalDateTime.now().minusMinutes(1));
        return GrievanceResponse.from(g);
    }

    // ===== 6. SLA MONITORING / DASHBOARD =====
    @Transactional(readOnly = true)
    public DashboardSummary dashboard() {
        long total = repo.count();
        long rejected = repo.countByStatus(GrievanceStatus.REJECTED);
        long resolved = repo.countByStatusIn(DONE);
        long open = repo.countByStatusIn(OPEN);
        long breachedOpen = repo.findAll().stream()
                .filter(g -> g.getStatus().isOpen())
                .filter(g -> g.isSlaBreached() || LocalDateTime.now().isAfter(g.getSlaDueAt()))
                .count();
        long resolvedInSla = repo.countByStatusInAndSlaBreachedFalse(DONE);

        double resolutionRate = (total - rejected) == 0 ? 0 : round(resolved * 100.0 / (total - rejected));
        double compliance = resolved == 0 ? 100 : round(resolvedInSla * 100.0 / resolved);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (GrievanceStatus s : GrievanceStatus.values()) {
            byStatus.put(s.name(), repo.countByStatus(s));
        }
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();

        return new DashboardSummary(citizenClient.countCitizens(),
                repo.countByCreatedAtAfter(monthStart), total, open, resolved,
                resolutionRate, breachedOpen, compliance, byStatus);
    }

    // ---------------------------------------------------------------------
    private Grievance find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grievance not found with id " + id));
    }

    private void addHistory(Grievance g, String action, GrievanceStatus from, GrievanceStatus to,
                            String remarks, String by) {
        historyRepo.save(new GrievanceHistory(g.getId(), action, from, to, remarks, by));
    }

    private static double round(double v) {
        return Math.round(v * 10) / 10.0;
    }
}