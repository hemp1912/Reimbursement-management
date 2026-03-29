package org.hem.reimbursementmanagement.Utils;

import org.hem.reimbursementmanagement.Entity.User;
import org.hem.reimbursementmanagement.Repository.UserRepository;
import org.hem.reimbursementmanagement.SecurityConfig.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {


    private final JwtService jwtService;
    private final UserRepository userRepository;

    public SecurityUtils(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        return auth.getName();
    }
}