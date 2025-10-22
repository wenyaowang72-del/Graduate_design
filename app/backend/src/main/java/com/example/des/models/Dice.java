package com.example.des.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Dice class represents dice system.
 * It contains basic dice message and method.
 *
 * Annotations:
 * - @Data: This Lombok annotation generates getters, setters, toString, equals, and hashCode methods.
 * - @NoArgsConstructor: This Lombok annotation generates a no-argument constructor.
 * - @JsonBackReference: Used to manage the circular reference when serializing the Role object.
 *   It indicates that the `role` field should be ignored during JSON serialization to prevent infinite recursion.
 *
 * @author Yuxing
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dice {

    /**
     * The number of Dice that need to roll
     */
    private int numOfDice;

    /**
     * The list of roll result
     */
    private List<Integer> result;

    /**
     * This method will return the result of the random roll
     *
     * @param numOfDice
     * @return List
     */
    public List<Integer> returnRandomNumbers(int numOfDice) {
        Random random = new Random();
        List<Integer> results = new ArrayList<>();
        for (int i = 0; i < numOfDice; i++) {
            results.add(random.nextInt(6) + 1);
        }
        return results;
    }
}
