package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// =============================================================
//  ExpenseApprovalAction
//  One row per approval decision on an expense.
//  Full audit trail — who approved/rejected when and with what comment.
//  step_sequence = 0 means manager pre-approval step.
// =============================================================
@Entity
@Table(
        name = "expense_approval_actions",
        indexes = {
                @Index(name = "idx_actions_expense",        columnList = "expense_id"),
                @Index(name = "idx_actions_approver",       columnList = "approver_id"),
                @Index(name = "idx_actions_approver_status",columnList = "approver_id, action")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpenseApprovalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_actions_expense"))
    private Expense expense;

    // The user who is assigned to approve at this step
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approver_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_actions_approver"))
    private User approver;

    // NULL when this is the manager pre-approval step (step_sequence = 0)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flow_id",
            foreignKey = @ForeignKey(name = "fk_actions_flow"))
    private ApprovalFlow flow;

    // 0 = manager pre-step, 1+ matches flow step sequence_order
    @Column(name = "step_sequence", nullable = false)
    @Builder.Default
    private int stepSequence = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20)
    @Builder.Default
    private ActionStatus action = ActionStatus.PENDING;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    // NULL until the approver actually acts
    @Column(name = "acted_at")
    private LocalDateTime actedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum ActionStatus {
        PENDING,    // Waiting for this approver to act
        APPROVED,   // This approver approved
        REJECTED    // This approver rejected
    }

    // ── Helper ─────────────────────────────────────────────────
    public void approve(String comment) {
        this.action = ActionStatus.APPROVED;
        this.comment = comment;
        this.actedAt = LocalDateTime.now();
    }

    public void reject(String comment) {
        this.action = ActionStatus.REJECTED;
        this.comment = comment;
        this.actedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return ActionStatus.PENDING.equals(this.action);
    }
}
