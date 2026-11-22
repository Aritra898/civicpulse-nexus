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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class GrievanceService {

    private static final Logger log = LoggerFactory.getLogger(GrievanceService.class);

    private final GrievanceRepository repo;
    private final GrievanceHistoryRepository historyRepo;
    private final CitizenClient citizenClient;

    public GrievanceService(GrievanceRepository repo,
                            GrievanceHistoryRepository historyRepo,
                            CitizenClient citizenClient) {
        this.repo = repo;
        this.historyRepo = historyRepo;
        this.citizenClient = citizenClient;
    }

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

    private Grievance find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grievance not found with id " + id));
    }

    private void addHistory(Grievance g, String action, GrievanceStatus from, GrievanceStatus to,
                            String remarks, String by) {
        historyRepo.save(new GrievanceHistory(g.getId(), action, from, to, remarks, by));
    }
}