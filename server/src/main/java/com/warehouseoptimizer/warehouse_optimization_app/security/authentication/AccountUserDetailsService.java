package com.warehouseoptimizer.warehouse_optimization_app.security.authentication;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
<<<<<<< HEAD
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
=======
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserPermissionRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

<<<<<<< HEAD
=======
import java.util.ArrayList;
import java.util.List;

>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
<<<<<<< HEAD

    public AccountUserDetailsService(
            AccountRepository accountRepository,
            RoleRepository roleRepository) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
=======
    private final UserPermissionRepository userPermissionRepository;

    public AccountUserDetailsService(
            AccountRepository accountRepository,
            RoleRepository roleRepository,
            UserPermissionRepository userPermissionRepository) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.userPermissionRepository = userPermissionRepository;
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + username));

        String roleName = roleRepository.findRoleNameById(account.getRoleId())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Role not found for user: " + username));

<<<<<<< HEAD
        return User.builder()
                .username(account.getUsername())
                .password(account.getPasswordHash())
                .roles(roleName)
=======
        // The role (e.g. ROLE_MANAGER) and every permission (e.g. WAREHOUSE_MANAGEMENT) become authorities
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName.toUpperCase()));
        for (String permission : userPermissionRepository.findPermissionNames(account.getId())) {
            authorities.add(new SimpleGrantedAuthority(permission));
        }

        return User.builder()
                .username(account.getUsername())
                .password(account.getPasswordHash())
                .authorities(authorities)
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
                .disabled(!account.isActive())
                .build();
    }
}