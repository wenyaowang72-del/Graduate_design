package com.example.des.models.dto;

import com.example.des.models.Game;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor // Added to allow default constructor for Jackson
public class GameSettingDto {

    /**
     * The time duration for a role to take action.
     */
    @NonNull
    private int stateActionDuration;

    /**
     * The time duration for players to add pros and cons arguments.
     */
    @NonNull
    private int argumentPhaseDuration;

    /**
     * The time duration for the final election phase.
     */
    @NonNull
    private int electionPhaseDuration;

    /**
     * The number of rounds of the game.
     */
    @NonNull
    private int numberOfRounds;

    // ObjectMapper instance
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Converts a JSON string into a GameSettingDto object.
     *
     * @param jsonString the JSON string to convert
     * @return the GameSettingDto object
     * @throws JsonProcessingException if the JSON string cannot be processed
     */
    public static GameSettingDto jsonStrToGameSettingDto(String jsonString) throws JsonProcessingException {
        return objectMapper.readValue(jsonString, GameSettingDto.class);
    }

    public Game.GameSettings toGameSettings() {
        return new Game.GameSettings(stateActionDuration, argumentPhaseDuration, electionPhaseDuration, numberOfRounds);
    }
}

