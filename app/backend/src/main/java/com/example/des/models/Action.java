package com.example.des.models;

import lombok.*;

import java.util.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * The Action class represents an action taken during a turn in the game.
 * It includes details such as the description of the action and a list of arguments associated with it.
 *
 * Annotations:
 *
 * - @Data: Lombok annotation that generates getters, setters, toString, equals, and hashCode methods automatically.
 * - @NoArgsConstructor: Lombok annotation that generates a no-argument constructor for the class.
 * - @AllArgsConstructor: Lombok annotation that generates a constructor with all class fields as parameters.
 *
 * The Action class provides methods to add arguments related to the action and retrieve them.
 *
 * Author: wenyao
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Action {

    /**
     * Description of the action.
     */
    @Setter(onMethod_ = @Synchronized)
    private String actionDescription;

    @Setter(onMethod_ = @Synchronized)
    private boolean isSuccess;

    private List<Integer> diceList;

    private boolean scored = false;
    // Getter and setter
    @Setter
    @Getter
    private int totalScore;


    /**
     * A list of arguments associated with this action.
     */
    private Set<Argument> arguments = Collections.synchronizedSet(new HashSet<>());



//    /**
//     * Adds an argument to the action.
//     *
//     * @param round The round in which the argument is made.
//     * @param role The role of the player making the argument.
//     * @param isValid Whether the argument is valid.
//     * @param description The content of the argument.
//     * @param isSupport Whether the argument is positive or negative.
//     */
//    public void addArgument(int round, Role role, boolean isValid, String description, boolean isSupport,Role senderRole,Player senderPlayer) {
//        Argument argument = new Argument(round, role, isValid, description, isSupport,senderRole,senderPlayer);
//        arguments.add(argument);
//    }
    public void addArgument(Argument argument) {
        arguments.add(argument);
    }

    public void removeArgument(Argument argument) {
        arguments.remove(argument);
    }



}
