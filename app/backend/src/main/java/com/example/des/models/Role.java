package com.example.des.models;

import com.example.des.enums.VoteEnum;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * The Role class represents a specific role that can be assigned to players in the system.
 * It includes details such as role name, description, and a collection of players assigned to the role.
 *
 * Annotations:
 * - @Data: Lombok annotation that generates getters, setters, toString, equals, and hashCode methods automatically.
 * - @NoArgsConstructor: Lombok annotation that generates a no-argument constructor for the class.
 * - @JsonManagedReference: Used to handle circular references during JSON serialization by marking this side as the parent in a bidirectional relationship.
 *
 * The Role class also provides utility methods to manage the players assigned to this role.
 *
 * Author: tongjia hu
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /**
     * The name of the role.
     */
    private String roleName;

    /**
     * A description of the role.
     */
    private String description;

    /**
     * The final target the role votes for.
     */
    private VoteEnum voteTarget;

    /**
     * The number of positive (smile face) reactions this role has received.
     */
    private int smileFace;

    /**
     * The number of negative (sad face) reactions this role has received.
     */
    private int sadFace;

    private Object voteLock = new Object();

    /**
     * The list of players associated with this role.
     *
     * Annotated with @JsonManagedReference to indicate that this is the parent side of the relationship.
     * This prevents issues with circular references during serialization when the `players` list contains `Player` objects
     * that reference back to their `Role`.
     */
    @JsonManagedReference
    private List<Player> players;

    /**
     * The three objectives that player set at the start of the game.
     * */
    private Set<String> objectives;

    private boolean objectiveConfirmed;

    /**
     * If a party gets a majority of seats, but not an overall majority, off table negotiation
     * key: name of the party
     * value: agree or disagree
     */
    private Map<String, Boolean> negotiation;

    private List<Action> actionList;
    public Role(String roleName, String description) {
        this.roleName = roleName;
        this.description = description;
    }

    {
        this.voteTarget = null;
        this.smileFace = 0;
        this.sadFace = 0;
        this.objectiveConfirmed = false;
        this.players = new ArrayList<>();
        this.objectives = new ConcurrentSkipListSet<>();
        this.negotiation = new ConcurrentHashMap<>();
    }

    /**
     * Adds a player to the players list.
     *
     * @param player The player to be added to this role.
     */
    public synchronized void addPlayer(Player player) {
        players.add(player);
    }

    /**
     * Removes a player from the players list by player ID.
     *
     * @param playerName The name of the player to be removed.
     */
    public synchronized void removePlayer(String playerName) {
        players.removeIf(player -> player.getName().equals(playerName));
    }

    public boolean hasLeader() {
        for(Player player: players) {
            if (player.isLeader()) {
                return true;
            }
        }
        return false;
    }

    public boolean addObjective(String objective) {
        if (!objectiveConfirmed) {
            this.objectives.add(objective);
            return true;
        }
        return false;
    }

    public boolean removeObjective(String objective) {
        if (!objectiveConfirmed) {
            this.objectives.remove(objective);
            return true;
        }
        return false;
    }

    public synchronized void addSmileFace() {
        smileFace++;
    }

    public synchronized void addSadFace() {
        sadFace++;
    }

    public int getVotes() {return Math.max(0, 1 + smileFace - sadFace);}
}
