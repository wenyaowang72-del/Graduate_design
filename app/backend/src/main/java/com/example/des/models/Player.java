package com.example.des.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Objects;

/**
 * The Player class represents a player in the system.
 * It contains basic player details such as player ID, name, and role.
 *
 * Annotations:
 * - @Data: This Lombok annotation generates getters, setters, toString, equals, and hashCode methods.
 * - @NoArgsConstructor: This Lombok annotation generates a no-argument constructor.
 * - @JsonBackReference: Used to manage the circular reference when serializing the Role object.
 *   It indicates that the `role` field should be ignored during JSON serialization to prevent infinite recursion.
 *
 * Author: tongjia hu
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {

//    /**
//     * The unique ID of the player.
//     */
//    private String playerId;

    /**
     * The name of the player.
     */
    private String name;

    /**
     * The role of the player.
     *
     * This field is annotated with @JsonBackReference to prevent circular references
     * during JSON serialization, since Role might have a reference back to Player.
     */
    @JsonBackReference
    @ToString.Exclude
    private Role role;

    private boolean isLeader;

    private Integer slotNumber;

    public Player(String name) {
        this.name = name;
        isLeader = false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; // Check if same object
        if (obj == null || getClass() != obj.getClass()) return false; // Check if type matches
        Player player = (Player) obj;
        return Objects.equals(name, player.name); // Compare names only
    }

}
