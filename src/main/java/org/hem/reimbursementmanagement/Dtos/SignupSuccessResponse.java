package org.hem.reimbursementmanagement.Dtos;

public class SignupSuccessResponse {
    private String token;
    private Long companyId;
    private String companyName;
    private String currency;
    private String currencySymbol;
    private String userEmail;
    private String userName;
    private String role;

    public SignupSuccessResponse(String token, Long companyId, String companyName,
                                 String currency, String currencySymbol,
                                 String userEmail, String userName, String role) {
        this.token = token;
        this.companyId = companyId;
        this.companyName = companyName;
        this.currency = currency;
        this.currencySymbol = currencySymbol;
        this.userEmail = userEmail;
        this.userName = userName;
        this.role = role;
    }

    // Getters
    public String getToken() { return token; }
    public Long getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getCurrency() { return currency; }
    public String getCurrencySymbol() { return currencySymbol; }
    public String getUserEmail() { return userEmail; }
    public String getUserName() { return userName; }
    public String getRole() { return role; }
}

