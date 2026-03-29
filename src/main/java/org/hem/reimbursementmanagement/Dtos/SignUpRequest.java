package org.hem.reimbursementmanagement.Dtos;

import org.hem.reimbursementmanagement.Entity.User;

public class SignUpRequest {
    private String name;
    private String email;
    private String password;
    private Long companyId;
    private String companyName;     // For first signup - auto-create company
    private String country;         // For first signup - country to set currency
    private User.Role role;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }
}

