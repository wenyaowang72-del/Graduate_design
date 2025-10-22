package com.example.des.services;

import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.models.Player;
import com.example.des.models.Role;
import com.example.des.models.dto.GameSettingDto;
import com.example.des.models.dto.SetObjectivesDto;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/**
 * RoomService interface is used for managing room content.
 * It provides functionalities to create a room, manage the players and
 * roles join in the room.
 * */
public interface RoomService {

    /**
     * Creates a new game room with the specified game settings.
     *
     * @param setup the game settings used to configure the new room
     * @return the ID of the newly created room
     */
    String createRoom(GameSettingDto setup);

    /**
     * Checks if a room with the given ID exists.
     *
     * @param roomId the ID of the room to check
     * @return true if the room exists, false otherwise
     */
    Boolean roomExists(String roomId);

    /**
     * Checks if a player with the given username exists in the specified room.
     *
     * @param roomId the ID of the room
     * @param username the player's username
     * @return true if the player exists in the room, false otherwise
     */
    Boolean playerExists(String roomId, String username);

    /**
     * Checks if a role with the given name exists in the specified room.
     *
     * @param roomId the ID of the room
     * @param username the name of the role to check
     * @return true if the role exists in the room, false otherwise
     */
    Boolean roleExists(String roomId, String username);

    /**
     * Checks if the specified room has reached its maximum player capacity.
     *
     * @param roomId the ID of the room
     * @return true if the room is full, false otherwise
     */
    Boolean roomIsFull(String roomId);

    /**
     * Adds a new player to the specified room.
     *
     * @param roomId the ID of the room
     * @param newPlayer the player object to be added
     */
    void addPlayerInRoom(String roomId, Player newPlayer);

    /**
     * Remove a player from the game
     * @param roomId the ID of the room
     * @param playerName the name of the player to be removed
     */
    void removePlayer(String roomId, String playerName);

    /**
     * Assigns a role to a player in the specified room.
     *
     * @param roomId the ID of the room
     * @param username the player's username
     * @param roleName the name of the role to assign
     * @param slotNumber the slot number assigned to the role
     * @return the name of the assigned role or an error message if assignment failed
     */
    String assignRoleToPlayer(String roomId, String username, String roleName, int slotNumber) throws OperationNotAllowedException;

    /**
     * Updates the objective of a specific role in the specified room using the provided operation.
     *
     * @param setObjectives the objective data to be applied
     * @param roomId the ID of the room
     * @param objectiveOperation the function to perform the desired objective update on a role
     * @param operation a string description of the operation (e.g., "added", "removed")
     * @return a message indicating the result of the update operation
     */
    boolean updateObjectives(SetObjectivesDto setObjectives, String roomId, BiFunction<Role, String, Boolean> objectiveOperation, String operation);
}
