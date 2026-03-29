package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// =============================================================
//  ApprovalFlowStep
//  One approver in the ordered sequence.
//  sequence_order: 1 = first approver after manager, 2 = second, etc.
// =============================================================
@Entity
@Table(
        name = "approval_flow_steps",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_flow_step_seq",
                columnNames = {"flow_id", "sequence_order"}
        ),
        indexes = {
                @Index(name = "idx_steps_flow",     columnList = "flow_id"),
                @Index(name = "idx_steps_flow_seq", columnList = "flow_id, sequence_order")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApprovalFlowStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flow_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_steps_flow"))
    private ApprovalFlow flow;

    // The user who will approve at this step (must be MANAGER or ADMIN)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approver_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_steps_approver"))
    private User approver;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;              // 1, 2, 3 ...

    @Column(name = "role_label", length = 100)
    private String roleLabel;              // display name e.g. "Finance", "Director"

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
