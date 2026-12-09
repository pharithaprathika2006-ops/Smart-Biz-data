package com.smartbiz.util;

import com.smartbiz.entity.enums.Role;
import com.smartbiz.exception.UnauthorizedException;
import com.smartbiz.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new UnauthorizedException("User is not authenticated.");
        }
        return details;
    }

    public static boolean hasRole(Role role) {
        return getCurrentUser().getRole() == role;
    }

    public static boolean isAdminOrManager() {
        Role role = getCurrentUser().getRole();
        return role == Role.ADMIN || role == Role.MANAGER;
    }
}
