package org.hem.reimbursementmanagement.Dtos;

public class AssignManagerRequest {
    private Long userId;
    private Long managerId;  // Manager's ID to assign

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getManagerId() { return managerId; }
    public void setManagerId(Long managerId) { this.managerId = managerId; }
}

