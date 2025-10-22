package com.example.des.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The Argument class represents an argument made by a player during the game.
 * It includes details such as the round number, the role of the player, the validity of the argument,
 * a description of the argument, and whether the argument is supportive or opposing.
 *
 * Annotations:
 * - @Data: Lombok annotation that generates getters, setters, toString, equals, and hashCode methods automatically.
 * - @NoArgsConstructor: Lombok annotation that generates a no-argument constructor for the class.
 * - @AllArgsConstructor: Lombok annotation that generates a constructor with all class fields as parameters.
 *
 * The Argument class provides a structure for capturing players' arguments and their context within the game.
 *
 * Author: wenyao
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Argument {

    /**
     * The round in which the argument was made.
     */
    private int round;

    /**
     * The role of the player making the argument.
     */
    private String role;

    /**
     * Indicates whether the argument is valid.
     */
    private boolean isValid;

    /**
     * The description of the argument.
     */
    private String description;

    /**
     * Indicates whether the argument is supportive (positive) or opposing (negative).
     */
    private boolean isSupport;

    /**
     * The argument sender Role
     */
    private String senderRole;

    /**
     * The argument sender User(Player)
     */
    private String senderUser;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Argument argument = (Argument) obj;
        return argument.getDescription().equals(this.description);
    }
}
