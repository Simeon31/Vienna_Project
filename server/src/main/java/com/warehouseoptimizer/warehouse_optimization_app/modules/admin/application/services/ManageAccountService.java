package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.ManageAccountUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserPermissionRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManageAccountService implements ManageAccountUseCase {
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserPermissionRepository userPermissionRepository;
    private static final int MIN_PASSWORD_LENGTH = 8;

    public ManageAccountService(AccountRepository accountRepository,
                                RoleRepository roleRepository,
                                PasswordEncoder passwordEncoder,
                                UserPermissionRepository userPermissionRepository) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userPermissionRepository = userPermissionRepository;
    }

    @Override
    public Account createAccount(String username, String email, String rawPassword, Integer roleId) {
        validatePassword(rawPassword);
        accountRepository.findByEmail(email).ifPresent(existing -> {
            throw new Account.DuplicateEmailException(email);
        });
        if (!roleRepository.existsById(roleId)) {
            throw new Account.RoleNotFoundException(roleId);
        }
        String passwordHash = passwordEncoder.encode(rawPassword);
        Account account = Account.createNew(username, email, passwordHash, roleId);
        return accountRepository.save(account);
    }

    @Override
    public Account editAccount(Integer accountId, String username, String email) {
        Account account = getAccountOrThrow(accountId);
        account.edit(username, email);
        return accountRepository.save(account);
    }

    @Override
    public Account activateAccount(Integer accountId) {
        Account account = getAccountOrThrow(accountId);
        account.activate();
        return accountRepository.save(account);
    }

    @Override
    public Account deactivateAccount(Integer accountId) {
        Account account = getAccountOrThrow(accountId);
        account.deactivate();
        return accountRepository.save(account);
    }

    @Override
<<<<<<< HEAD
    public Account assignRole(Integer accountId, Integer roleId) {
        Account account = getAccountOrThrow(accountId);

        if (!roleRepository.existsById(roleId)) {
            throw new Account.RoleNotFoundException(roleId);
        }

        account.assignRole(roleId);

        return accountRepository.save(account);
=======
    @Transactional
    public Account assignRole(Integer accountId, Integer roleId) {
        Account account = getAccountOrThrow(accountId);

        String roleName = roleRepository.findRoleNameById(roleId)
                .orElseThrow(() -> new Account.RoleNotFoundException(roleId));

        account.assignRole(roleId);
        Account saved = accountRepository.save(account);

        // Warehouse and store access only exist for managers, so other roles must not keep them
        if (!roleName.equalsIgnoreCase("MANAGER")) {
            userPermissionRepository.replacePermissions(accountId, List.of());
        }

        return saved;
    }

    @Override
    public Account getAccount(Integer accountId) {
        return getAccountOrThrow(accountId);
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public void changePassword(Integer accountId, String rawPassword) {
        validatePassword(rawPassword);
        Account account = getAccountOrThrow(accountId);
        account.changePassword(passwordEncoder.encode(rawPassword));
        accountRepository.save(account);
    }

    private static void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must have at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    private Account getAccountOrThrow(Integer accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));
    }
}
