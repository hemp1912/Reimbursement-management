package org.hem.reimbursementmanagement.Service;

import org.hem.reimbursementmanagement.Dtos.AssignManagerRequest;
import org.hem.reimbursementmanagement.Dtos.CreateEmployeeRequest;
import org.hem.reimbursementmanagement.Dtos.UpdateRoleRequest;
import org.hem.reimbursementmanagement.Entity.Company;
import org.hem.reimbursementmanagement.Entity.User;
import org.hem.reimbursementmanagement.Repository.CompanyRepository;
import org.hem.reimbursementmanagement.Repository.UserRepository;
import org.hem.reimbursementmanagement.Utils.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, CompanyRepository companyRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Admin creates a new employee or manager in their company
     */
    public ResponseEntity<?> createEmployee(CreateEmployeeRequest request, Long companyId) {
        // Validate required fields
        if (request.getEmail() == null || request.getPassword() == null || request.getName() == null) {
            return ResponseEntity.badRequest()
                    .body("name, email, and password are required");
        }

        // Check if email already exists in the company
        if (userRepository.existsByEmailAndCompanyId(request.getEmail(), companyId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already exists in this company");
        }

        // Validate role
        String role = request.getRole() != null ? request.getRole() : "EMPLOYEE";
        if (!role.equals("EMPLOYEE") && !role.equals("MANAGER")) {
            return ResponseEntity.badRequest()
                    .body("Role must be EMPLOYEE or MANAGER");
        }

        // Get company
        Optional<Company> companyOpt = companyRepository.findById(companyId);
        if (!companyOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Company not found");
        }

        // Create user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.valueOf(role));
        user.setActive(true);
        user.setManagerApprover(false);
        user.setCompany(companyOpt.get());

        // Assign manager if provided
        if (request.getManagerId() != null) {
            Optional<User> manager = userRepository.findById(request.getManagerId());
            if (manager.isPresent() && manager.get().getCompany().getId().equals(companyId)) {
                user.setManager(manager.get());
            } else {
                return ResponseEntity.badRequest()
                        .body("Invalid manager ID or manager not in same company");
            }
        }

        User saved = userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Employee created successfully with ID: " + saved.getId());
    }

    /**
     * Admin changes a user's role (Employee ↔ Manager)
     */
    public ResponseEntity<?> changeRole(UpdateRoleRequest request, Long companyId) {
        if (request.getUserId() == null || request.getRole() == null) {
            return ResponseEntity.badRequest()
                    .body("userId and role are required");
        }

        // Validate role
        if (!request.getRole().equals("EMPLOYEE") && !request.getRole().equals("MANAGER")) {
            return ResponseEntity.badRequest()
                    .body("Role must be EMPLOYEE or MANAGER");
        }

        // Find user
        Optional<User> userOpt = userRepository.findById(request.getUserId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        User user = userOpt.get();

        // Verify user belongs to admin's company
        if (!user.getCompany().getId().equals(companyId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Cannot modify user from different company");
        }

        // Prevent changing ADMIN role
        if (user.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.badRequest()
                    .body("Cannot change ADMIN role");
        }

        // Update role
        user.setRole(User.Role.valueOf(request.getRole()));
        userRepository.save(user);

        return ResponseEntity.ok("User role changed to " + request.getRole());
    }

    /**
     * Admin assigns or changes a manager for an employee
     */
    public ResponseEntity<?> assignManager(AssignManagerRequest request, Long companyId) {
        if (request.getUserId() == null) {
            return ResponseEntity.badRequest()
                    .body("userId is required");
        }

        // Find employee
        Optional<User> employeeOpt = userRepository.findById(request.getUserId());
        if (!employeeOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found");
        }

        User employee = employeeOpt.get();

        // Verify employee belongs to admin's company
        if (!employee.getCompany().getId().equals(companyId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Cannot modify user from different company");
        }

        // If managerId is null, remove manager (clear manager relationship)
        if (request.getManagerId() == null) {
            employee.setManager(null);
            userRepository.save(employee);
            return ResponseEntity.ok("Manager removed from employee");
        }

        // Find manager
        Optional<User> managerOpt = userRepository.findById(request.getManagerId());
        if (!managerOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Manager not found");
        }

        User manager = managerOpt.get();

        // Verify manager belongs to same company
        if (!manager.getCompany().getId().equals(companyId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Manager must be from same company");
        }

        // Verify manager is actually a MANAGER
        if (!manager.getRole().equals(User.Role.MANAGER)) {
            return ResponseEntity.badRequest()
                    .body("Selected user must have MANAGER role");
        }

        // Assign manager
        employee.setManager(manager);
        userRepository.save(employee);

        return ResponseEntity.ok("Manager assigned successfully");
    }

    /**
     * Admin gets all employees in their company
     */
    public ResponseEntity<?> getAllEmployees(Long companyId) {
        List<User> employees = userRepository.findAllByCompanyId(companyId);
        return ResponseEntity.ok(employees);
    }

    /**
     * Admin gets all managers in their company
     */
    public ResponseEntity<?> getAllManagers(Long companyId) {
        List<User> managers = userRepository.findAllByCompanyIdAndRole(companyId, User.Role.MANAGER);
        return ResponseEntity.ok(managers);
    }

    /**
     * Admin gets all employees under a specific manager
     */
    public ResponseEntity<?> getEmployeesByManager(Long managerId, Long companyId) {
        Optional<User> managerOpt = userRepository.findById(managerId);
        if (!managerOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Manager not found");
        }

        User manager = managerOpt.get();
        if (!manager.getCompany().getId().equals(companyId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Manager not in your company");
        }

        List<User> subordinates = userRepository.findAllByManagerId(managerId);
        return ResponseEntity.ok(subordinates);
    }

    public Long getAdminCompanyId() {
        String email = SecurityUtils.getCurrentUsername();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        return user.getCompany().getId();
    }
}

