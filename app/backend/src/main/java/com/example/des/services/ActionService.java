package com.example.des.services;

import com.example.des.models.Action;
import com.example.des.models.Argument;
import com.example.des.models.dto.ActionDto;
import com.example.des.models.vo.ScoreResultVo;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Set;

/**
 * Service interface for managing game actions.
 */
public interface ActionService {

    /**
     * Stores an action for a specific role in a given round within a game room.
     *
     * @param roomId     the ID of the game room
     * @param round      the round number
     * @param role       the role associated with the action
     * @throws JsonProcessingException if there is an error during JSON serialization
     */
    void storeAction(String roomId, int round, String role, Action action) throws JsonProcessingException;

    /**
     * Retrieves the JSON representation of an action for a specific role in a given round.
     *
     * @param roomId the ID of the game room
     * @param round  the round number
     * @param role   the role associated with the action
     * @return a JSON string representing the action, or {@code null} if not found
     */
    String getActionJson(String roomId, int round, String role);

    /**
     * Retrieves a list of JSON representations of all actions in a given round within a game room.
     *
     * @param roomId the ID of the game room
     * @param round  the round number
     * @return a list of JSON strings representing the actions in the round, or an empty list if none exist
     */
    List<String> getActionJsonsByRound(String roomId, int round);

//    /**
//     * Stores an argument for an action.
//     * @param roomId
//     * @param round
//     * @param role
//     * @param actionDto
//     * @throws JsonProcessingException
//     */
//    void storeArguments(String roomId, int round, String role, ActionDto actionDto) throws JsonProcessingException;
    /**
     * Adds a new action to the game and automatically confirms it if it's the first action.
     *
     * @param roomId    the room ID
     * @param actionDto the action data
     * @return true if this was the first action and game state was advanced, false otherwise
     * @throws Exception if an error occurs
     */
    boolean addAction(String roomId, ActionDto actionDto) throws Exception;

    /**
     * Adds an argument to the current action for a room.
     *
     * @param roomId    the room ID
     * @param argument  the argument to add
     */
    void addArgumentForRoom(String roomId, Argument argument);


    /**
     * Removes an argument from the current action for a room.
     *
     * @param roomId    the room ID
     * @param argument  the argument to remove
     */
    void removeArgumentForRoom(String roomId, Argument argument);


    /**
     * Retrieves all arguments for the current action in a room.
     *
     * @param roomId the room ID
     * @return a set of arguments for the current action
     */
    Set<Argument> getCurrentArguments(String roomId);


    /**
     * Retrieves the current action for a room.
     *
     * @param roomId the room ID
     * @return the current action
     */
    Action getCurrentAction(String roomId);

    void updateArgumentForRoom(String description, boolean valid,String roomId);

    List<Integer> rollDice(String roomId);

    ScoreResultVo calculateScore(String roomId) throws Exception;

    /**
     * Get all the actions for the current round
     *
     * @param roomId the room ID
     * @return a list of action dto for the current round
     */
    List<Action> getActionsForCurrentRound(String roomId) throws JsonProcessingException;
}

