package com.warehouseoptimizer.warehouse_optimization_app.security.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

/** Who is logged in: name, role (e.g. MANAGER) and permissions (e.g. WAREHOUSE_MANAGEMENT). */
public record CurrentUserResponse(String username, String role, List<String> permissions) {

    static CurrentUserResponse from(Authentication authentication) {
        String role = null;
        List<String> permissions = new java.util.ArrayList<>();

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name.startsWith("ROLE_")) {
                role = name.substring("ROLE_".length());
            } else if (!name.startsWith("FACTOR_")) {
                // FACTOR_* only says how someone logged in (e.g. with a password), it is no permission
                permissions.add(name);
            }
        }

        return new CurrentUserResponse(authentication.getName(), role, permissions.stream().sorted().toList());
    }
}