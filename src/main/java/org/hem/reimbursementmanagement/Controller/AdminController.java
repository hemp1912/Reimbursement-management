package org.hem.reimbursementmanagement.Controller;

import org.hem.reimbursementmanagement.Dtos.AssignManagerRequest;
import org.hem.reimbursementmanagement.Dtos.CreateEmployeeRequest;
import org.hem.reimbursementmanagement.Dtos.UpdateRoleRequest;
import org.hem.reimbursementmanagement.Entity.User;
import org.hem.reimbursementmanagement.Repository.UserRepository;
import org.hem.reimbursementmanagement.SecurityConfig.JwtService;
import org.hem.reimbursementmanagement.SecurityConfig.SecurityConfig;
import org.hem.reimbursementmanagement.Service.AdminService;
import org.hem.reimbursementmanagement.Utils.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")  // All endpoints require ADMIN role
public class AdminController {

    private final AdminService adminService;// To get authenticated admin's details

    public AdminController(AdminService adminService, JwtService jwtService) {
        this.adminService = adminService;
    }

    /**
     * Create a new employee or manager in admin's company
     * POST /api/admin/employees
     */
    @PostMapping("/employees")
    public ResponseEntity<?> createEmployee(@RequestBody CreateEmployeeRequest request) {
        // Get company ID from authenticated admin (from JWT or session)
        Long companyId = adminService.getAdminCompanyId();
        return adminService.createEmployee(request, companyId);
    }

    /**
     * Change a user's role (Employee ↔ Manager)
     * PUT /api/admin/employees/{userId}/role
     */
    @PutMapping("/employees/{userId}/role")
    public ResponseEntity<?> changeRole(@PathVariable Long userId, @RequestBody UpdateRoleRequest request) {
        request.setUserId(userId);
        Long companyId = adminService.getAdminCompanyId();
        return adminService.changeRole(request, companyId);
    }

    /**
     * Assign or change manager for an employee
     * PUT /api/admin/employees/{userId}/manager
     */
    @PutMapping("/employees/{userId}/manager")
    public ResponseEntity<?> assignManager(@PathVariable Long userId, @RequestBody AssignManagerRequest request) {
        request.setUserId(userId);
        Long companyId = adminService.getAdminCompanyId();
        return adminService.assignManager(request, companyId);
    }

    /**
     * Remove manager from an employee
     * DELETE /api/admin/employees/{userId}/manager
     */
    @DeleteMapping("/employees/{userId}/manager")
    public ResponseEntity<?> removeManager(@PathVariable Long userId) {
        AssignManagerRequest request = new AssignManagerRequest();
        request.setUserId(userId);
        request.setManagerId(null);  // null = remove manager
        Long companyId = adminService.getAdminCompanyId();
        return adminService.assignManager(request, companyId);
    }

    /**
     * Get all employees in admin's company
     * GET /api/admin/employees
     */
    @GetMapping("/employees")
    public ResponseEntity<?> getAllEmployees() {
        Long companyId = adminService.getAdminCompanyId();
        return adminService.getAllEmployees(companyId);
    }

    /**
     * Get all managers in admin's company
     * GET /api/admin/managers
     */
    @GetMapping("/managers")
    public ResponseEntity<?> getAllManagers() {
        Long companyId = adminService.getAdminCompanyId();
        return adminService.getAllManagers(companyId);
    }

    /**
     * Get all employees under a specific manager
     * GET /api/admin/managers/{managerId}/subordinates
     */
    @GetMapping("/managers/{managerId}/subordinates")
    public ResponseEntity<?> getEmployeesByManager(@PathVariable Long managerId) {
        Long companyId = adminService.getAdminCompanyId();
        return adminService.getEmployeesByManager(managerId, companyId);
    }


}


