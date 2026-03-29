package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Employee's own expenses — ordered newest first
    List<Expense> findAllByEmployeeIdOrderBySubmittedAtDesc(Long employeeId);

    // All expenses in a company (Admin view)
    List<Expense> findAllByCompanyIdOrderBySubmittedAtDesc(Long companyId);

    // Filter by status
    List<Expense> findAllByEmployeeIdAndStatus(Long employeeId, Expense.Status status);

    List<Expense> findAllByCompanyIdAndStatus(Long companyId, Expense.Status status);

    // Count pending expenses for a company (dashboard widget)
    long countByCompanyIdAndStatus(Long companyId, Expense.Status status);
}