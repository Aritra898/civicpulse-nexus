package com.civicpulse.budget.web;

import com.civicpulse.budget.domain.DepartmentBudget;
import com.civicpulse.budget.domain.Expense;
import com.civicpulse.budget.dto.*;
import com.civicpulse.budget.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER')")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentBudget create(@Valid @RequestBody BudgetRequest r, Authentication a) {
        return service.create(r, a.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<DepartmentBudget> list(@RequestParam(defaultValue = "2026-27") String fiscalYear) {
        return service.list(fiscalYear);
    }

    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public UtilizationReport report(@RequestParam(defaultValue = "2026-27") String fiscalYear) {
        return service.report(fiscalYear);
    }

    @PostMapping("/{id}/expenses")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER')")
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(@PathVariable Long id, @Valid @RequestBody ExpenseRequest r, Authentication a) {
        return service.addManualExpense(id, r, a.getName());
    }

    @GetMapping("/{id}/expenses")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<Expense> expenses(@PathVariable Long id) {
        return service.expensesOf(id);
    }

    @GetMapping("/{id}/categories")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<CategoryTotal> categories(@PathVariable Long id) {
        return service.categories(id);
    }
}