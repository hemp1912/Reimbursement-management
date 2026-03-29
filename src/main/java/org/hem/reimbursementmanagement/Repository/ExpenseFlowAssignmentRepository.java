package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.ExpenseFlowAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpenseFlowAssignmentRepository
        extends JpaRepository<ExpenseFlowAssignment, Long> {

    Optional<ExpenseFlowAssignment> findByExpenseId(Long expenseId);
}