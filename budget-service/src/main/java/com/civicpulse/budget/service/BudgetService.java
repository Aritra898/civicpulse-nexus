package com.civicpulse.budget.service;

import com.civicpulse.budget.domain.DepartmentBudget;
import com.civicpulse.budget.domain.Expense;
import com.civicpulse.budget.dto.*;
import com.civicpulse.budget.exception.BusinessRuleException;
import com.civicpulse.budget.exception.NotFoundException;
import com.civicpulse.budget.repository.BudgetRepository;
import com.civicpulse.budget.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetService {
    private final BudgetRepository budgets;
    private final ExpenseRepository expenses;
    private final AuditService audit;

    @Transactional
    public DepartmentBudget create(BudgetRequest r, String actor) {
        if (budgets.existsByDepartmentAndFiscalYear(r.department(), r.fiscalYear()))
            throw new BusinessRuleException("Budget already exists for this department and year");
        var b = new DepartmentBudget();
        b.setDepartment(r.department());
        b.setFiscalYear(r.fiscalYear());
        b.setAllocatedAmount(r.allocatedAmount());
        budgets.save(b);
        audit.log(actor, "BUDGET_CREATED", "budget", b.getId(), r.department() + " " + r.fiscalYear());
        return b;
    }

    // Manual expense typed by a commissioner. BLOCKED if it would exceed the allocation.
    @Transactional
    public Expense addManualExpense(Long budgetId, ExpenseRequest r, String actor) {
        var b = budgets.findById(budgetId).orElseThrow(() -> new NotFoundException("Budget " + budgetId));
        if (b.getSpentAmount().add(r.amount()).compareTo(b.getAllocatedAmount()) > 0)
            throw new BusinessRuleException("Expense exceeds the remaining budget");
        String ref = "MAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return save(b, r.category(), r.amount(), r.description(), "MANUAL", ref, actor);
    }

    // Called by the Kafka consumer for every PAID welfare disbursement.
    // The money is ALREADY paid, so it is always recorded, even above the allocation.
    @Transactional
    public void recordDisbursement(String department, String fiscalYear, BigDecimal amount,
                                   String reference, String description) {
        if (expenses.existsBySourceRef(reference)) {
            log.info("Event {} already processed, skipping", reference);
            return;
        }
        var b = budgets.findByDepartmentAndFiscalYear(department, fiscalYear)
                .orElseThrow(() -> new NotFoundException("No budget for " + department + " " + fiscalYear));
        save(b, "WELFARE_PAYOUT", amount, description, "DISBURSEMENT", reference, "kafka-consumer");
        if (utilization(b).compareTo(BigDecimal.valueOf(95)) >= 0)
            log.warn("ALERT: {} budget is {}% utilized", department, utilization(b));
    }

    private Expense save(DepartmentBudget b, String cat, BigDecimal amt, String desc,
                         String type, String ref, String actor) {
        var e = new Expense();
        e.setBudgetId(b.getId());
        e.setCategory(cat);
        e.setAmount(amt);
        e.setDescription(desc);
        e.setSourceType(type);
        e.setSourceRef(ref);
        expenses.save(e);
        b.setSpentAmount(b.getSpentAmount().add(amt));
        audit.log(actor, "EXPENSE_RECORDED", "expense", e.getId(), ref + " " + amt);
        return e;
    }

    // ---------- reporting ----------
    @Transactional(readOnly = true)
    public UtilizationReport report(String fiscalYear) {
        var rows = budgets.findByFiscalYearOrderByDepartment(fiscalYear).stream()
                .map(b -> new UtilizationRow(b.getId(), b.getDepartment(), b.getAllocatedAmount(),
                        b.getSpentAmount(), b.getAllocatedAmount().subtract(b.getSpentAmount()),
                        utilization(b), status(utilization(b))))
                .toList();
        BigDecimal alloc = rows.stream().map(UtilizationRow::allocated).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = rows.stream().map(UtilizationRow::spent).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new UtilizationReport(fiscalYear, alloc, spent, percent(spent, alloc), rows);
    }

    @Transactional(readOnly = true)
    public List<DepartmentBudget> list(String fiscalYear) {
        return budgets.findByFiscalYearOrderByDepartment(fiscalYear);
    }

    @Transactional(readOnly = true)
    public List<Expense> expensesOf(Long budgetId) {
        return expenses.findByBudgetIdOrderByCreatedAtDesc(budgetId);
    }

    @Transactional(readOnly = true)
    public List<CategoryTotal> categories(Long budgetId) {
        return expenses.totalsByCategory(budgetId);
    }

    private BigDecimal utilization(DepartmentBudget b) {
        return percent(b.getSpentAmount(), b.getAllocatedAmount());
    }

    private static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        return whole.signum() == 0 ? BigDecimal.ZERO
                : part.multiply(BigDecimal.valueOf(100)).divide(whole, 1, RoundingMode.HALF_UP);
    }

    // traffic-light status shown in React: green / amber / red
    private static String status(BigDecimal pct) {
        if (pct.compareTo(BigDecimal.valueOf(95)) >= 0) return "CRITICAL";
        if (pct.compareTo(BigDecimal.valueOf(80)) >= 0) return "WATCH";
        return "HEALTHY";
    }
}