package com.example.des.util;

import com.example.des.models.Role;
import lombok.Data;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The RoleHolder class is responsible for managing a collection of roles.
 * It acts as a container that holds role instances, allowing for easy access
 * and manipulation of roles within a game context.
 * <p>
 * This class is defined as a Spring component with a prototype scope,
 * meaning that a new instance of RoleHolder will be created each time it is requested.
 * </p>
 */
@Data
@Component
@Scope("prototype")
public class RoleHolder {

    /** A map that holds roles identified by their names. */
    Map<String, Role> roleMap = new ConcurrentHashMap<>();

    /**
     * Constructs a new RoleHolder instance and initializes the role map
     * with predefined roles.
     */
    public RoleHolder() {
        roleMap.put("Hofstad Network", new Role("Hofstad Network", "Hofstad Network"));
        roleMap.put("Saudi Arabia", new Role("Saudi Arabia", "Saudi Arabia"));
        roleMap.put("New Thule", new Role("New Thule", "New Thule"));
        roleMap.put("The Dutch Coalition Government", new Role("The Dutch Coalition Government", "The Dutch Coalition Government"));
        roleMap.put("The Dutch Emergency Services", new Role("The Dutch Emergency Services", "The Dutch Emergency Services"));
        roleMap.put("Geert Wilders", new Role("Geert Wilders", "Geert Wilders"));
        roleMap.put("Russia", new Role("Russia", "Russia"));
    }

    /**
     * Adds a new role to the role map.
     * @param role The role to add.
     */
    public void addRole(Role role) {
        roleMap.put(role.getRoleName(), role);
    }

    /**
     * Retrieves a role from the role map by name.
     * @param roleName The name of the role to retrieve.
     * @return The role, or null if not found.
     */
    public Role getRole(String roleName) {
        return roleMap.get(roleName);
    }

    /**
     * Removes a role from the role map by name.
     * @param roleName The name of the role to remove.
     * @return The removed role, or null if not found.
     */
    public Role removeRole(String roleName) {
        return roleMap.remove(roleName);
    }

    /**
     * Checks if the role map contains a role with the specified name.
     * @param roleName The name of the role to check.
     * @return True if the role exists, false otherwise.
     */
    public boolean hasRole(String roleName) {
        return roleMap.containsKey(roleName);
    }
}

