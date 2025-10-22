package com.example.des.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DiceTest {
        private Dice dice;

        @BeforeEach
        public void setUp() {
            dice = new Dice();
        }

        @Test
        public void testReturnRandomNumbers() {
            int numOfDice = 5;
            List<Integer> results = dice.returnRandomNumbers(numOfDice);

            assertEquals(numOfDice, results.size(), "The number of results should match the number of dice.");

            for (int result : results) {
                assertTrue(result >= 1 && result <= 6, "Each dice roll should be between 1 and 6.");
            }
        }

        @Test
        public void testReturnRandomNumbersWithZeroDice() {
            int numOfDice = 0;
            List<Integer> results = dice.returnRandomNumbers(numOfDice);

            assertTrue(results.isEmpty(), "The result should be an empty list when no dice are rolled.");
        }

        @Test
        public void testReturnRandomNumbersWithNegativeDice() {
            int numOfDice = -3;
            List<Integer> results = dice.returnRandomNumbers(numOfDice);

            assertTrue(results.isEmpty(), "The result should be an empty list when a negative number of dice is rolled.");
        }
}