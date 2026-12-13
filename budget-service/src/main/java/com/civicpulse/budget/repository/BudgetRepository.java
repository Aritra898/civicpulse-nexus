package com.civicpulse.budget.repository;

import com.civicpulse.budget.domain.DepartmentBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<DepartmentBudget, Long> {
    Optional<DepartmentBudget> findByDepartmentAndFiscalYear(String department, String fiscalYear);
    boolean existsByDepartmentAndFiscalYear(String department, String fiscalYear);
    List<DepartmentBudget> findByFiscalYearOrderByDepartment(String fiscalYear);
}