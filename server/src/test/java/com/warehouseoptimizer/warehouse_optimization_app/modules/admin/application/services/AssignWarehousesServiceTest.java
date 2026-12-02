package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserWarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssignWarehousesServiceTest {

    private final FakeAccountRepository accounts = new FakeAccountRepository();
    private final FakeRoleRepository roles = new FakeRoleRepository();
    private final FakeUserWarehouseRepository userWarehouses = new FakeUserWarehouseRepository();
    private final AssignWarehousesService service = new AssignWarehousesService(accounts, roles, userWarehouses);

    @Test
    void assignsWarehousesToEmployee() {
        accounts.account = new Account(5, "anna", "anna@test.com", "hash", true, 3);

        service.assignWarehouses(5, List.of(1L, 2L, 2L));

        assertEquals(List.of(1L, 2L), userWarehouses.saved);
        assertEquals(List.of(1L, 2L), service.getAssignedWarehouses(5));
    }

    @Test
    void assignsWarehousesToManager() {
        accounts.account = new Account(5, "max", "max@test.com", "hash", true, 2);

        service.assignWarehouses(5, List.of(3L));

        assertEquals(List.of(3L), userWarehouses.saved);
    }

    @Test
    void rejectsAdmin() {
        accounts.account = new Account(5, "admin", "admin@test.com", "hash", true, 1);

        assertThrows(IllegalArgumentException.class, () -> service.assignWarehouses(5, List.of(1L)));
    }

    @Test
    void rejectsUnknownWarehouse() {
        accounts.account = new Account(5, "anna", "anna@test.com", "hash", true, 3);

        assertThrows(IllegalArgumentException.class, () -> service.assignWarehouses(5, List.of(99L)));
    }

    @Test
    void rejectsUnknownAccount() {
        assertThrows(Account.AccountNotFoundException.class, () -> service.assignWarehouses(5, List.of(1L)));
    }

    private static class FakeAccountRepository implements AccountRepository {
        Account account;

        public Account save(Account account) { return account; }
        public Optional<Account> findById(Integer id) {
            return account != null && account.getId().equals(id) ? Optional.of(account) : Optional.empty();
        }
        public Optional<Account> findByEmail(String email) { return Optional.empty(); }
        public Optional<Account> findByUsername(String username) { return Optional.empty(); }
        public List<Account> findAll() { return account == null ? List.of() : List.of(account); }
    }

    private static class FakeRoleRepository implements RoleRepository {
        private final Map<Integer, String> names = Map.of(1, "ADMIN", 2, "MANAGER", 3, "EMPLOYEE");

        public boolean existsById(Integer roleId) { return names.containsKey(roleId); }
        public Optional<String> findRoleNameById(Integer roleId) { return Optional.ofNullable(names.get(roleId)); }
    }

    private static class FakeUserWarehouseRepository implements UserWarehouseRepository {
        List<Long> saved = new ArrayList<>();

        public void replaceWarehouses(Integer userId, List<Long> warehouseIds) { saved = new ArrayList<>(warehouseIds); }
        public List<Long> findWarehouseIds(Integer userId) { return saved; }
        public boolean warehouseExists(Long warehouseId) { return warehouseId < 10; }
    }
}
