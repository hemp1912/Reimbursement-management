package org.hem.reimbursementmanagement.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_users_email_company",
                        columnNames = {"email", "company_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    // ── Primary Key ────────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Company FK ─────────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_users_company"))
    private Company company;

    // ── Basic fields ───────────────────────────────────────────
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 512)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    // ── Self-referential manager relationship ──────────────────
    // An Employee's direct manager (also a User in the same company).
    // When a manager is deleted, manager_id is set to NULL (not cascade delete).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = true,
            foreignKey = @ForeignKey(name = "fk_users_manager"))
    private User manager;

    // All employees reporting to this user (if this user is a Manager)
    @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY)
    @Builder.Default
    private List<User> subordinates = new ArrayList<>();

    // ── Manager-approver flag ──────────────────────────────────
    // If TRUE → this employee's expenses route to their manager FIRST
    // before entering the configured approval flow.
    @Column(name = "is_manager_approver", nullable = false)
    private boolean isManagerApprover = false;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    // ── Timestamps ─────────────────────────────────────────────
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ── Expense relationships ──────────────────────────────────
    // Expenses submitted by this user (as Employee)
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Expense> submittedExpenses = new ArrayList<>();

    // Approval actions taken by this user (as Manager/Admin)
    @OneToMany(mappedBy = "approver", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ExpenseApprovalAction> approvalActions = new ArrayList<>();

    // ── Role Enum ──────────────────────────────────────────────
    public enum Role {
        ADMIN,
        MANAGER,
        EMPLOYEE
    }

    // ── Helper methods ─────────────────────────────────────────
    public boolean isAdmin() {
        return Role.ADMIN.equals(this.role);
    }

    public boolean isManager() {
        return Role.MANAGER.equals(this.role);
    }

    public boolean isEmployee() {
        return Role.EMPLOYEE.equals(this.role);
    }

    /** Returns true if this user has a manager AND that manager is an approver. */
    public boolean hasManagerApprover() {
        return this.manager != null && this.manager.isManagerApprover();
    }
}
