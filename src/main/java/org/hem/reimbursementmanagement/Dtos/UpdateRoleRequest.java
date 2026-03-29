package org.hem.reimbursementmanagement.Dtos;

public class UpdateRoleRequest {
    private Long userId;
    private String role;  // EMPLOYEE or MANAGER

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}

