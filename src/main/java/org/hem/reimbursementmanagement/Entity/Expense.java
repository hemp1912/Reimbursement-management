package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "expenses",
        indexes = {
                @Index(name = "idx_expenses_employee",     columnList = "employee_id"),
                @Index(name = "idx_expenses_company",      columnList = "company_id"),
                @Index(name = "idx_expenses_status",       columnList = "status"),
                @Index(name = "idx_expenses_company_date", columnList = "company_id, expense_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense {

    // ── Primary Key ────────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Core FKs ───────────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_expenses_employee"))
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_expenses_company"))
    private Company company;

    // ── Expense details ────────────────────────────────────────
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Amount as entered by the employee (in their chosen currency)
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    // The currency the employee chose when submitting (e.g. "USD", "EUR")
    @Column(name = "submitted_currency", nullable = false, length = 10)
    private String submittedCurrency;

    // Amount after conversion to the company's default currency
    @Column(name = "converted_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal convertedAmount;

    // Exchange rate used at submission time — stored for audit
    @Column(name = "exchange_rate", nullable = false, precision = 20, scale = 8)
    private BigDecimal exchangeRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private Category category;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    // Cloudinary or S3 URL for the uploaded receipt image
    @Column(name = "receipt_url", length = 1024)
    private String receiptUrl;

    // ── Workflow state ─────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;

    // Tracks which step in the approval flow is currently waiting.
    // 0 = manager pre-approval step, 1+ = flow step sequence_order
    @Column(name = "current_step_seq", nullable = false)
    @Builder.Default
    private int currentStepSeq = 0;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    // Set when expense reaches terminal state (APPROVED or REJECTED)
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ── Approval relationships ─────────────────────────────────
    // All approval actions taken on this expense (full audit trail)
    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<ExpenseApprovalAction> approvalActions = new ArrayList<>();

    // The flow this expense was assigned to at submission
    @OneToOne(mappedBy = "expense", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private ExpenseFlowAssignment flowAssignment;

    // ── Enums ──────────────────────────────────────────────────
    public enum Status {
        PENDING,        // Just submitted, waiting for first approver
        UNDER_REVIEW,   // At least one approver has acted, more pending
        APPROVED,       // All required approvals obtained
        REJECTED        // Rejected at any step
    }

    public enum Category {
        TRAVEL,
        FOOD_AND_BEVERAGE,
        ACCOMMODATION,
        OFFICE_SUPPLIES,
        SOFTWARE_AND_TOOLS,
        MEDICAL,
        TRAINING,
        ENTERTAINMENT,
        COMMUNICATION,
        OTHER
    }

    // ── Helper methods ─────────────────────────────────────────
    public boolean isPending() {
        return Status.PENDING.equals(this.status);
    }

    public boolean isUnderReview() {
        return Status.UNDER_REVIEW.equals(this.status);
    }

    public boolean isApproved() {
        return Status.APPROVED.equals(this.status);
    }

    public boolean isRejected() {
        return Status.REJECTED.equals(this.status);
    }

    public boolean isResolved() {
        return isApproved() || isRejected();
    }

    /** Mark as approved and set resolved timestamp. */
    public void markApproved() {
        this.status = Status.APPROVED;
        this.resolvedAt = LocalDateTime.now();
    }

    /** Mark as rejected with a reason and set resolved timestamp. */
    public void markRejected(String reason) {
        this.status = Status.REJECTED;
        this.rejectionReason = reason;
        this.resolvedAt = LocalDateTime.now();
    }

    /** Advance to the next approval step in the flow. */
    public void advanceToStep(int nextSeq) {
        this.currentStepSeq = nextSeq;
        this.status = Status.UNDER_REVIEW;
    }
}