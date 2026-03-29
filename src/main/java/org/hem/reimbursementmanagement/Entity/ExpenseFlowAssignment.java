package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// =============================================================
//  ExpenseFlowAssignment
//  Links a submitted expense to its approval flow.
//  Created once at submission time. One flow per expense (UNIQUE).
// =============================================================
@Entity
@Table(name = "expense_flow_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseFlowAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One-to-one: each expense belongs to exactly one flow
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_efa_expense"))
    private Expense expense;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flow_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_efa_flow"))
    private ApprovalFlow flow;

    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private LocalDateTime assignedAt;
}
