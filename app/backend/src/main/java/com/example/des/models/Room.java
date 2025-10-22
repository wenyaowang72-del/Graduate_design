package com.example.des.models;

import com.example.des.util.RoleHolder;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Represents a game room which contains roles and players.
 * Author: tongjia hu
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    /**
     * Unique identifier for the room.
     */
    private String id;

    private User facilitator;

    /**
     * Set of roles available in the room.
     */
    private final RoleHolder roleHolder = new RoleHolder();

    /**
     * Set of players currently in the room.
     */
    private Set<Player> waitingPlayers = new HashSet<>();

    /**
     * The game that this room is associated with.
     *
     * The @JsonBackReference annotation indicates that this is the back
     * reference in a bidirectional relationship. During serialization,
     * this field will be ignored to avoid infinite recursion.
     */
    @JsonBackReference
    private Game game;

    /**
     * Used to lock player changes when calculating the total amount
     * of players.
     */
    @JsonIgnore
    private ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Adds a player to the room.
     *
     * @param player The player to be added.
     */
    public void addPlayer(Player player) {
        lock.writeLock().lock();
        try {
            waitingPlayers.add(player);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Removes a player from the room.
     *
     * @param player The player to be removed.
     */
    public void removePlayer(Player player) {
        lock.writeLock().lock();
        try {
            waitingPlayers.remove(player);
            for(Role role: roleHolder.getRoleMap().values()) {
                role.getPlayers().remove(player);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Removes a player from the room using their player name.
     *
     * @param playerName The name of the player to be removed.
     */
    public void removePlayer(String playerName) {
        lock.writeLock().lock();
        try {
            waitingPlayers.removeIf(player -> player.getName().equals(playerName));
            for(Role role: roleHolder.getRoleMap().values()) {
                role.getPlayers().removeIf(player -> player.getName().equals(playerName));
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Assigns a role to a player.
     * If the player already has a role, they are removed from that role.
     * If the role has a leader, the player is marked as a leader.
     *
     * @param player The player to whom the role is assigned.
     * @param role The role to be assigned to the player.
     */
    public void chooseRole(Player player, Role role) {

        if (hasPlayerName(player.getName())) {
            synchronized (player) {
                // remove player from previous role
                if (player.getRole() != null) {
                    player.getRole().removePlayer(player.getName());
                }
                // Set the new role for the player
                player.setRole(role);
                // Add the player to the new role
                role.addPlayer(player);
                System.out.println("new Role: " + role.getRoleName() + " " + role.getPlayers());

                // If the role has no leader, mark this player as the leader
                if (!role.hasLeader()) {
                    player.setLeader(true);
                }

                waitingPlayers.remove(player);
            }
        } else {
            throw new NoSuchElementException("the player " + player + " does not exist in this game");
        }

    }


    /**
     * Calculate total players in the room
     * @return amount of players
     */
    public int getTotalPlayers() {
        lock.readLock().lock();
        try {
            Integer count = 0;
            Map<String, Role> roleMap = roleHolder.getRoleMap();

            for (Role role: roleMap.values()) {
                count += role.getPlayers().size();
            }
            count += waitingPlayers.size();
            return count;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Determine whether the player's name is already existed in the game
     * @param name player name
     * @return true: player already exists
     */
    public boolean hasPlayerName(String name) {
        lock.readLock().lock();
        try {
            Map<String, Role> roleMap = roleHolder.getRoleMap();

            // Check all the players who has chosen role.
            for (Role role: roleMap.values()) {
                for (Player player: role.getPlayers()) {
                    if (player.getName().equalsIgnoreCase(name)) {
                        return true;
                    }
                }
            }

            // Check all the waiting players
            for (Player player: waitingPlayers) {
                if (player.getName().equalsIgnoreCase(name)) {
                    return true;
                }
            }

            return false;
        } finally {
            lock.readLock().unlock();
        }
    }

    public Player getPlayerByName(String name) {
        lock.readLock().lock();
        try {
            Map<String, Role> roleMap = roleHolder.getRoleMap();

            // Check all the players who has chosen role.
            for (Role role: roleMap.values()) {
                for (Player player: role.getPlayers()) {
                    if (player.getName().equals(name)) {
                        return player;
                    }
                }
            }

            // Check all the waiting players
            for (Player player: waitingPlayers) {
                if (player.getName().equals(name)) {
                    return player;
                }
            }

            return null;
        } finally {
            lock.readLock().unlock();
        }
    }

}

