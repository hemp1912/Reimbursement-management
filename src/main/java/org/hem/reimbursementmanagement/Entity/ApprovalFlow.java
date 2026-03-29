package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//public class Approvalentities {
//}
@Entity
@Table(name = "approval_flows",
        indexes = @Index(name = "idx_flows_company", columnList = "company_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApprovalFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_flows_company"))
    private Company company;

    @Column(name = "name", nullable = false, length = 255)
    private String name;                    // e.g. "Standard 3-Level Approval"

    @Column(name = "description", length = 512)
    private String description;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private boolean isDefault = false;      // only one default per company

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false,
            foreignKey = @ForeignKey(name = "fk_flows_created_by"))
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Ordered steps — always loaded in sequence_order ASC
    @OneToMany(mappedBy = "flow", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sequenceOrder ASC")
    @Builder.Default
    private List<ApprovalFlowStep> steps = new ArrayList<>();

    // Conditional rules attached to this flow
    @OneToMany(mappedBy = "flow", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ApprovalRule> rules = new ArrayList<>();
}


