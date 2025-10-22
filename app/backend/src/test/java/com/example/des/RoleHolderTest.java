package com.example.des;

import com.example.des.models.Role;
import com.example.des.util.RoleHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class RoleHolderTest {

    private RoleHolder roleHolder;

    @BeforeEach
    public void setUp() {
        roleHolder = new RoleHolder();
    }

    @Test
    public void testInitialiseRoleHolderWithDefaultRole() {
        // Verify that the default constructor correctly initializes 7 predefined roles
        assertEquals(7, roleHolder.getRoleMap().size());
        assertNotNull(roleHolder.getRole("Hofstad Network"));
        assertNotNull(roleHolder.getRole("Saudi Arabia"));
        assertNotNull(roleHolder.getRole("New Thule"));
        assertNotNull(roleHolder.getRole("The Dutch Coalition Government"));
        assertNotNull(roleHolder.getRole("The Dutch Emergency Services"));
        assertNotNull(roleHolder.getRole("Geert Wilders"));
        assertNotNull(roleHolder.getRole("Russia"));
    }

    @Test
    public void testAddNullRole() {
        // Test that adding a null role should be properly handled
        assertThrows(NullPointerException.class, () -> {
            roleHolder.addRole(null);
        });
    }


    @Test
    public void testAddNewRole() {
        String roleName = "Testing Role";
        String roleDescription = "Testing Description";
        Role role = new Role(roleName, roleDescription);
        roleHolder.addRole(role);

        assertEquals(role, roleHolder.getRoleMap().get(roleName));
    }

    @Test
    public void testAddRoleWithExistingRoleName() {
        String roleName = "Hofstad Network";
        String roleDescription = "Testing Description";
        Role role = new Role(roleName, roleDescription);

        assertNotEquals(role, roleHolder.getRoleMap().get(roleName));
        roleHolder.addRole(role);
        assertEquals(role, roleHolder.getRoleMap().get(roleName));
    }

    @Test
    public void testGetRoleWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            roleHolder.getRole(null);
        });
    }

    @Test
    public void testRemoveRoleWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            roleHolder.removeRole(null);
        });
    }

    @Test
    public void testHasRoleWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            roleHolder.hasRole(null);
        });
    }

    @Test
    public void testRetrieveRole() {
        String roleName = "Testing Role";
        String roleDescription = "Testing Description";
        Role role = new Role(roleName, roleDescription);
        roleHolder.addRole(role);
        Role retrieveRole = roleHolder.getRoleMap().get(roleName);

        assertEquals(role, retrieveRole);
    }

    @Test
    public void testRetrieveANonExistentRole() {
        String roleName = "Testing Role";
        assertNull(roleHolder.getRoleMap().get(roleName));
    }

    @Test
    public void testRemoveRole() {
        String roleName = "Hofstad Network";
        assertNotNull(roleHolder.getRoleMap().get(roleName));

        roleHolder.removeRole(roleName);
        assertNull(roleHolder.getRoleMap().get(roleName));
    }

    @Test
    public void testRemoveNonExistingRole() {
        String roleName = "Testing Role";
        assertNull(roleHolder.getRoleMap().get(roleName));
    }

    @Test
    public void testCheckExistenceOfRole() {
        String existingRole = "Hofstad Network";
        String nonExistingRole = "Testing Role";

        assertTrue(roleHolder.hasRole(existingRole));
        assertFalse(roleHolder.hasRole(nonExistingRole));
    }

    @Test
    public void testOperationsOnEmptyRoleHolder() {
        // Create a new empty RoleHolder (without default roles)
        RoleHolder emptyRoleHolder = new RoleHolder();

        // Clear default roles
        for (String roleName : new ArrayList<>(emptyRoleHolder.getRoleMap().keySet())) {
            emptyRoleHolder.removeRole(roleName);
        }

        // Verify container is empty
        assertEquals(0, emptyRoleHolder.getRoleMap().size());

        // Test operations on empty container
        assertNull(emptyRoleHolder.getRole("Any Role"));
        assertNull(emptyRoleHolder.removeRole("Any Role"));
        assertFalse(emptyRoleHolder.hasRole("Any Role"));

        // Add a role to the empty container and verify
        Role newRole = new Role("New Role", "Description");
        emptyRoleHolder.addRole(newRole);
        assertEquals(1, emptyRoleHolder.getRoleMap().size());
        assertEquals(newRole, emptyRoleHolder.getRole("New Role"));
    }
}