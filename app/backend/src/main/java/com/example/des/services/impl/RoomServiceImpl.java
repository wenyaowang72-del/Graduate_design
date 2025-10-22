package com.example.des.services.impl;

import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.models.*;
import com.example.des.models.dto.GameSettingDto;
import com.example.des.models.dto.SetObjectivesDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.services.GameService;
import com.example.des.services.RoomService;
import com.example.des.util.RedisService;
import com.example.des.util.StaticData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

@Slf4j
@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    RedisService redisService;

    @Autowired
    GameService gameService;

    @Override
    public String createRoom(GameSettingDto setup){
        log.debug("start creating room...");

        // Get unique id from redis
        String roomId = redisService.nextRoomId();
        log.info("New roomID generated: " + roomId);

        // initialize the room
        Room room = new Room();
        room.setId(roomId);
        //TODO: Add real facilitator
        room.setFacilitator(new User("Facilitator", "123"));

        // Initialize the game
        Game game = new Game(room, setup.toGameSettings());
        gameService.addGame(game);

        // return gameId
        log.debug("finish creating room...");

        return roomId;
    }

    @Override
    public Boolean roomExists(String roomId) {
        return gameService.isValidGame(roomId);
    }

    @Override
    public Boolean playerExists(String roomId, String username) {
        return getRoom(roomId).hasPlayerName(username);
    }

    @Override
    public Boolean roleExists(String roomId, String role) {
        return getRoom(roomId).getRoleHolder().hasRole(role);
    }

    @Override
    public Boolean roomIsFull(String roomId) {
        return getRoom(roomId).getTotalPlayers() >= StaticData.ROOM_CAPACITY;
    }

    @Override
    public void addPlayerInRoom(String roomId, Player newPlayer) {
        getRoom(roomId).addPlayer(newPlayer);
    }

    @Override
    public void removePlayer(String roomId, String playerName) {
        getRoom(roomId).removePlayer(playerName);
    }

    @Override
    public String assignRoleToPlayer(String roomId, String username, String roleName, int slotNumber) throws OperationNotAllowedException {
        Room room = getRoom(roomId);

        Player player = room.getPlayerByName(username);
        Role role = room.getRoleHolder().getRole(roleName);

        synchronized (role) {
            if (slotOccupied(role, slotNumber)) {
                throw new OperationNotAllowedException("slot " + slotNumber + " has been occupied!");
            } if (role.getPlayers().size() >= 3) {
                // slots are all full
                throw new OperationNotAllowedException("role " + roleName + " already has three players!");
            } else {
                player.setSlotNumber(slotNumber);
                room.chooseRole(player, role);
            }
        }

        return "Player " + player.getName() +
                " has chosen role " + player.getRole().getRoleName() +
                " in slot " + player.getSlotNumber();
    }

    @Override
    public boolean updateObjectives(SetObjectivesDto objectivesDto, String roomId, BiFunction<Role, String, Boolean> objectiveOperation, String operation) {
        String roleName = objectivesDto.getRoleName();
        log.debug("Updating objectives for role: " + roleName);

        // get game context
        Role role = getRoom(roomId).getRoleHolder().getRole(roleName);

        return objectiveOperation.apply(role, objectivesDto.getObjective());
    }
    
    private Room getRoom(String roomId) {
        return gameService.getGameContext(roomId).getRoom();
    }

    private boolean slotOccupied(Role role, int soleNumber) {
        for (Player player: role.getPlayers()) {
            if (player.getSlotNumber() == soleNumber) {
                return true;
            }
        }
        return false;
    }
}
