
package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserWarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssignWarehousesServiceTest {

    private final FakeAccountRepository accounts = new FakeAccountRepository();
    private final FakeRoleRepository roles = new FakeRoleRepository();
    private final FakeUserWarehouseRepository userWarehouses = new FakeUserWarehouseRepository();

    private final AssignWarehousesService service =
            new AssignWarehousesService(accounts, roles, userWarehouses);

    @Test
    void assignsSingleWarehouseToEmployee() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));

        assertEquals(List.of(1L), userWarehouses.findWarehouseIds(5));
        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
    }

    @Test
    void assignsSingleWarehouseToManager() {
        accounts.save(new Account(
                5, "max", "max@test.com", "hash", true, 2));

        service.assignWarehouses(5, List.of(3L));

        assertEquals(List.of(3L), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void rejectsMultipleWarehouses() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(1L, 2L))
        );

        assertEquals(List.of(), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void rejectsDuplicateWarehouseIds() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(1L, 1L))
        );

        assertEquals(List.of(), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void replacesExistingWarehouseAssignment() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));
        assertEquals(List.of(1L), service.getAssignedWarehouses(5));

        service.assignWarehouses(5, List.of(2L));
        assertEquals(List.of(2L), service.getAssignedWarehouses(5));
    }

    @Test
    void assigningSameWarehouseDoesNotCreateDuplicate() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));
        service.assignWarehouses(5, List.of(1L));

        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
    }

    @Test
    void allowsMultipleUsersInSameWarehouse() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        accounts.save(new Account(
                6, "max", "max@test.com", "hash", true, 2));

        service.assignWarehouses(5, List.of(1L));
        service.assignWarehouses(6, List.of(1L));

        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
        assertEquals(List.of(1L), service.getAssignedWarehouses(6));
    }

    @Test
    void rejectsAdmin() {
        accounts.save(new Account(
                5, "admin", "admin@test.com", "hash", true, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(1L))
        );
    }

    @Test
    void rejectsUnknownWarehouse() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(99L))
        );
    }

    @Test
    void rejectsUnknownAccount() {
        assertThrows(
                Account.AccountNotFoundException.class,
                () -> service.assignWarehouses(5, List.of(1L))
        );
    }

    @Test
    void rejectsNullWarehouseList() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, null)
        );
    }

    @Test
    void rejectsNullWarehouseId() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(
                        5, Collections.singletonList(null))
        );
    }

    @Test
    void removesExistingWarehouseAssignment() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));
        service.assignWarehouses(5, List.of());

        assertEquals(List.of(), service.getAssignedWarehouses(5));
    }

    @Test
    void invalidReassignmentPreservesExistingAssignment() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(99L))
        );

        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
    }

    @Test
    void rejectsInactiveEmployee() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", false, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(1L))
        );

        assertEquals(List.of(), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void rejectsInactiveManager() {
        accounts.save(new Account(
                5, "max", "max@test.com", "hash", false, 2));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(1L))
        );

        assertEquals(List.of(), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void rejectsInactiveWarehouse() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(4L))
        );

        assertEquals(List.of(), userWarehouses.findWarehouseIds(5));
    }

    @Test
    void inactiveWarehouseReassignmentPreservesExistingAssignment() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(4L))
        );

        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
    }

    @Test
    void allowsRemovingAssignmentFromInactiveAccount() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));

        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", false, 3));

        service.assignWarehouses(5, List.of());

        assertEquals(List.of(), service.getAssignedWarehouses(5));
    }

    @Test
    void inactiveAccountReassignmentPreservesExistingAssignment() {
        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", true, 3));

        service.assignWarehouses(5, List.of(1L));

        accounts.save(new Account(
                5, "anna", "anna@test.com", "hash", false, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignWarehouses(5, List.of(2L))
        );

        assertEquals(List.of(1L), service.getAssignedWarehouses(5));
    }

    private static class FakeAccountRepository implements AccountRepository {

        private final Map<Integer, Account> accounts = new HashMap<>();

        @Override
        public Account save(Account account) {
            accounts.put(account.getId(), account);
            return account;
        }

        @Override
        public Optional<Account> findById(Integer id) {
            return Optional.ofNullable(accounts.get(id));
        }

        @Override
        public Optional<Account> findByEmail(String email) {
            return Optional.empty();
        }

        @Override
        public Optional<Account> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public List<Account> findAll() {
            return new ArrayList<>(accounts.values());
        }
    }

    private static class FakeRoleRepository implements RoleRepository {

        private final Map<Integer, String> names =
                Map.of(1, "ADMIN", 2, "MANAGER", 3, "EMPLOYEE");

        @Override
        public boolean existsById(Integer roleId) {
            return names.containsKey(roleId);
        }

        @Override
        public Optional<String> findRoleNameById(Integer roleId) {
            return Optional.ofNullable(names.get(roleId));
        }
    }

    private static class FakeUserWarehouseRepository
            implements UserWarehouseRepository {

        private final Map<Integer, List<Long>> assignments =
                new HashMap<>();

        private final Map<Long, Boolean> warehouses =
                Map.of(
                        1L, true,
                        2L, true,
                        3L, true,
                        4L, false
                );

        @Override
        public void replaceWarehouses(
                Integer userId, List<Long> warehouseIds) {

            assignments.put(userId, new ArrayList<>(warehouseIds));
        }

        @Override
        public List<Long> findWarehouseIds(Integer userId) {
            return assignments.getOrDefault(userId, List.of());
        }

        @Override
        public boolean warehouseExists(Long warehouseId) {
            return warehouses.containsKey(warehouseId);
        }

        @Override
        public boolean isWarehouseActive(Long warehouseId) {
            return Boolean.TRUE.equals(warehouses.get(warehouseId));
        }
    }
}
