package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.ExpenseApprovalAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseApprovalActionRepository
        extends JpaRepository<ExpenseApprovalAction, Long> {

    // All actions for an expense — full timeline
    List<ExpenseApprovalAction> findAllByExpenseIdOrderByCreatedAtAsc(Long expenseId);

    // Current pending action for an approver on an expense
    Optional<ExpenseApprovalAction> findByExpenseIdAndApproverIdAndAction(
            Long expenseId, Long approverId, ExpenseApprovalAction.ActionStatus action);

    // ── Manager inbox query ────────────────────────────────────
    // All expenses waiting for a specific approver (PENDING status)
    @Query("""
        SELECT a FROM ExpenseApprovalAction a
        JOIN FETCH a.expense e
        JOIN FETCH e.employee emp
        WHERE a.approver.id = :approverId
          AND a.action = 'PENDING'
        ORDER BY a.createdAt ASC
    """)
    List<ExpenseApprovalAction> findPendingByApproverId(@Param("approverId") Long approverId);

    @Query("""
        SELECT COUNT(a) FROM ExpenseApprovalAction a
        WHERE a.expense.id = :expenseId
          AND a.flow.id    = :flowId
          AND a.action     = 'APPROVED'
    """)
    long countApprovedActions(@Param("expenseId") Long expenseId,
                              @Param("flowId")    Long flowId);

    // Check if a specific approver has approved this expense
    @Query("""
        SELECT COUNT(a) > 0 FROM ExpenseApprovalAction a
        WHERE a.expense.id  = :expenseId
          AND a.approver.id = :approverId
          AND a.action      = 'APPROVED'
    """)
    boolean hasApproverApproved(@Param("expenseId")  Long expenseId,
                                @Param("approverId") Long approverId);
}