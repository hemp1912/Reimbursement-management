package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// =============================================================
//  ApprovalRule
//  Conditional logic attached to an approval flow.
//
//  PERCENTAGE       → X% of approvers approve → auto-approve
//  SPECIFIC_APPROVER → specific user approves → auto-approve
//  HYBRID           → PERCENTAGE OR SPECIFIC_APPROVER
// =============================================================
@Entity
@Table(name = "approval_rules",
        indexes = @Index(name = "idx_rules_flow", columnList = "flow_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApprovalRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flow_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_rules_flow"))
    private ApprovalFlow flow;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 25)
    private RuleType ruleType;

    // For PERCENTAGE and HYBRID — e.g. 60.00 means 60%
    @Column(name = "percentage_threshold", precision = 5, scale = 2)
    private BigDecimal percentageThreshold;

    // For SPECIFIC_APPROVER and HYBRID — the named approver (e.g. CFO)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specific_approver_id",
            foreignKey = @ForeignKey(name = "fk_rules_specific_approver"))
    private User specificApprover;

    @Column(name = "description", length = 512)
    private String description;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum RuleType {
        PERCENTAGE,
        SPECIFIC_APPROVER,
        HYBRID
    }
}
