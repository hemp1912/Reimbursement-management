package org.hem.reimbursementmanagement.Service;


import org.hem.reimbursementmanagement.Dtos.SignUpRequest;
import org.hem.reimbursementmanagement.Entity.Company;
import org.hem.reimbursementmanagement.Entity.User;
import org.hem.reimbursementmanagement.Repository.CompanyRepository;
import org.hem.reimbursementmanagement.Repository.UserRepository;
import org.hem.reimbursementmanagement.SecurityConfig.JwtService;
import org.hem.reimbursementmanagement.Utils.CurrencyMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationService(UserRepository userRepository,
                               CompanyRepository companyRepository,
                               PasswordEncoder passwordEncoder,
                               JwtService jwtService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public ResponseEntity<?> signup(SignUpRequest request) {
        // Validate required fields
        if (request.getEmail() == null || request.getPassword() == null
                || request.getName() == null) {
            return ResponseEntity.badRequest()
                    .body("name, email, and password are required");
        }

        // Determine if this is a first-time signup (company auto-creation)
        boolean isFirstSignup = isFirstSignup(request);

        Company company = null;

        if (isFirstSignup) {
            // First signup - auto-create company and set user as ADMIN
            if (request.getCompanyName() == null || request.getCompanyName().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("For first signup, companyName is required");
            }

            // Get country from request, default to "US" if not provided
            String country = request.getCountry() != null ? request.getCountry() : "US";

            // Get currency info based on country
            CurrencyMapper.CurrencyInfo currencyInfo = CurrencyMapper.getCurrency(country);

            // Create new company
            company = Company.builder()
                    .name(request.getCompanyName())
                    .country(country)
                    .currencyCode(currencyInfo.getCode())
                    .currencyName(currencyInfo.getName())
                    .currencySymbol(currencyInfo.getSymbol())
                    .build();

            company = companyRepository.save(company);
        } else {
            // Existing company signup
            if (request.getCompanyId() == null) {
                return ResponseEntity.badRequest()
                        .body("companyId is required");
            }

            // Check if email already exists in the company
            if (userRepository.existsByEmailAndCompanyId(request.getEmail(), request.getCompanyId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Email already exists in this company");
            }

            // Verify company exists
            company = companyRepository.findById(request.getCompanyId())
                    .orElse(null);

            if (company == null) {
                return ResponseEntity.badRequest()
                        .body("Invalid companyId: " + request.getCompanyId() +
                              ". Company does not exist.");
            }
        }

        // Create new user
        User.Role userRole = isFirstSignup ? User.Role.ADMIN :
                             (request.getRole() != null ? request.getRole() : User.Role.EMPLOYEE);

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .company(company)
                .role(userRole)
                .isActive(true)
                .isManagerApprover(false)
                .build();

        User saved = userRepository.save(user);

        // Create UserDetails for JWT generation
        UserDetails principal = createUserDetails(saved);

        // Generate JWT token
        String token = jwtService.generateToken(principal);

        // Return JWT response (only token, like login)
        return ResponseEntity.status(HttpStatus.CREATED).body(new org.hem.reimbursementmanagement.Dtos.JwtResponse(token));
    }

    /**
     * Determine if this is a first-time signup:
     * - companyId is null AND companyName is provided, OR
     * - companyId is null (no existing company)
     */
    private boolean isFirstSignup(SignUpRequest request) {
        // If companyName is provided, it's a first signup with auto-create
        if (request.getCompanyName() != null && !request.getCompanyName().isEmpty()) {
            return true;
        }

        // If both companyId and companyName are null, also consider it first signup
        // (user will be prompted to provide company details)
        return request.getCompanyId() == null;
    }

    /**
     * Helper method to create UserDetails from User entity for JWT generation
     */
    private UserDetails createUserDetails(User user) {
        Collection<? extends GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.isActive())
                .build();
    }
}





