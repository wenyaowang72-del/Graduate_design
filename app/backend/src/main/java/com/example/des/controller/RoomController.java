package com.example.des.controller;

import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.exceptions.UserNotFoundException;
import com.example.des.models.*;
import com.example.des.models.dto.*;
import com.example.des.models.dto.historyData.GameHistoryDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.models.dto.synchronizeData.SynDataDto;
import com.example.des.services.GameService;
import com.example.des.services.RoomService;
import com.example.des.util.StaticData;
import com.example.des.util.StompMessageUtil;
import com.example.des.util.TimerBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.web.bind.annotation.*;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/room")
public class RoomController {

    private final GameService gameService;
    private final RoomService roomService;
    private final SimpMessagingTemplate messagingTemplate;
    private final StompMessageUtil stompMessageUtil;
    private final TimerBuilder timerBuilder;

    @GetMapping
    private boolean find(String roomId) {
        log.debug("start finding room...");

        return gameService.getGameContext(roomId) != null;
    }

    @PostMapping
    @ResponseBody
    public String create(@RequestBody GameSettingDto setup) {
        return roomService.createRoom(setup);
    }

    @MessageMapping("/join/{roomId}")
    public void handleJoin(@Payload JoinPlayerDto joinPlayer, @DestinationVariable String roomId
            , @Header("reply-to") String replyTo) throws Exception{
        log.debug("Joining");


        // 检查用户名是否为null或空
        if (joinPlayer.getUsername() == null || joinPlayer.getUsername().trim().isEmpty()) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "join", "Username cannot be null or empty");
            return;
        }

        // if the room does not exist
        if (!roomService.roomExists(roomId)) {
            sendErrorMessage(replyTo, roomId, "Room does not exist", "join", HttpStatus.NOT_FOUND);
            return;
        }

        if (joinPlayer.getUsername().equalsIgnoreCase("Facilitator")) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "join", "Your name cannot be 'Facilitator'");
            return;
        }

        // Check if the room is full
        if (roomService.roomIsFull(roomId)) {
            sendErrorMessage(replyTo, roomId, "Room is full", "join", HttpStatus.SERVICE_UNAVAILABLE);
            return;
        }

        String username = joinPlayer.getUsername();

        // If the player's name already exists
        if (roomService.playerExists(roomId, username)) {
            String message = "Player name " + username +
                    " already exists, please use another name";
            sendErrorMessage(replyTo, roomId, message, "join", HttpStatus.BAD_REQUEST);
        } else {
            // Add player into the room
            Player player = joinPlayer.toPlayer();
            roomService.addPlayerInRoom(roomId, player);

            // Notify all players in the room
            String message  = "Player " + username + " has join the game";
            log.debug("Join: " + message );

            ResponseMessage responseMessageToPrivate = new ResponseMessage(HttpStatus.OK.getCode(), "join", joinPlayer, message);
            messagingTemplate.convertAndSend(replyTo, responseMessageToPrivate);

            int totalRound = gameService.getGameContext(roomId).getSettings().getNumberOfRounds();
            String roundMessage = "Total number of rounds: " + totalRound;
            ResponseMessage totalRoundMessage = new ResponseMessage(HttpStatus.OK.getCode(), "total round",
                    totalRound , roundMessage);
            messagingTemplate.convertAndSend(replyTo, totalRoundMessage);

            ResponseMessage responseMessageToRoom = new ResponseMessage(HttpStatus.OK.getCode(), "join", joinPlayer, message);
            messagingTemplate.convertAndSend("/topic/room/" + roomId, responseMessageToRoom);
        }
    }

    @MessageMapping("/removePlayer/{roomId}/{playerName}")
    public void handleRemove(@DestinationVariable String roomId,
                             @DestinationVariable String playerName,
                             @Header("reply-to") String replyTo) {
        // if the room does not exist
        if (!roomService.roomExists(roomId)) {
            sendErrorMessage(replyTo, roomId, "Room does not exist", "remove player", HttpStatus.NOT_FOUND);
            return;
        }
        if (playerName.equalsIgnoreCase("Facilitator")) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "remove player", "Your cannot remove the Facilitator");
            return;
        }

        // handle remove
        roomService.removePlayer(roomId, playerName);

        // broadcast remove message
        stompMessageUtil.broadcastToRoom(roomId, "remove player", playerName);
    }

    @MessageMapping("/chooseRole/{roomId}")
    public void handleChooseRole(@Payload ChooseRoleDto chooseRoleDto, @DestinationVariable String roomId
            , @Header("reply-to") String replyTo){
        // get game by roomId
        Game game = gameService.getGameContext(roomId);
        log.info("Choose Role:");

        // if the room does not exist
        if (!roomService.roomExists(roomId)) {
            sendErrorMessage(replyTo, roomId, "Join: Room does not exist", "choose role", HttpStatus.NOT_FOUND);
            return;
        }

        String username = chooseRoleDto.getUsername();
        String roleName = chooseRoleDto.getRoleName();
        int slotNumber = chooseRoleDto.getSlotNumber();
        log.info("Choose Role:" + username + " " + roleName + " " + slotNumber);


        if (roomService.playerExists(roomId, username) && roomService.roleExists(roomId, roleName)) {

            try {
                String message = roomService.assignRoleToPlayer(roomId, username, roleName, slotNumber);
            log.info(message);

                sendSuccessMessage(replyTo, roomId, message, "choose role");
                ResponseMessage responseMessageToRoom = new ResponseMessage(HttpStatus.OK.getCode(), "choose role", chooseRoleDto, message);
                messagingTemplate.convertAndSend("/topic/room/" + roomId, responseMessageToRoom);
            } catch (OperationNotAllowedException e) {
                // slot is occupied
                sendErrorMessage(replyTo, roomId, e.getMessage(), "choose role", HttpStatus.BAD_REQUEST);
            }

        } else {
            String message = "Player name " + username +
                    " or Role name " + roleName + " not found ";
            sendErrorMessage(replyTo, roomId, message, "choose role", HttpStatus.BAD_REQUEST);
        }

    }

    @MessageMapping("/changeGameState/{roomId}")
    public void turnToSetObjectiveStage(@Payload ChangeGameStateDto changeGameStateDto,
                                        @DestinationVariable String roomId,
                                        @Header("reply-to") String replyTo){
        if (!roomService.roomExists(roomId)) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "change game state", "Room does not exist");
            return;
        }

        // Check if is changing to game start
        if (changeGameStateDto.getChangeToState().equals("game start")) {
            timerBuilder.setActionTimer(gameService.getGameContext(roomId));
            gameService.gameBegin(roomId);
        }

        // notify player to change game state
        ResponseMessage responseMessageToRoom = new ResponseMessage(HttpStatus.OK.getCode(), "change game state",
                changeGameStateDto, "Game state change to" + changeGameStateDto.getChangeToState());
        stompMessageUtil.broadcastToRoom(roomId, responseMessageToRoom);
    }

    @MessageMapping("/addObjective/{roomId}")
    public void handleAddObjective(@Payload SetObjectivesDto objectivesDto,
                                   @DestinationVariable String roomId,
                                   @Header("reply-to") String replyTo) throws Exception {
        String roleName = objectivesDto.getRoleName();

        if (!roomService.roomExists(roomId)) {
            sendErrorMessage(replyTo, roomId, "Room does not exist", "objective", HttpStatus.NOT_FOUND);
            return;
        } else if (!roomService.roleExists(roomId, roleName)) {
            sendErrorMessage(replyTo, roomId, "Role not found", "objective", HttpStatus.NOT_FOUND);
            return;
        }

        boolean succeed = roomService.updateObjectives(objectivesDto, roomId, Role::addObjective, "added");
        String message = succeed ? "Objective has been added successfully for role " + roleName + " in room " + roomId :
                "Objective not added: the objectives have been confirmed for role " + roleName + " in room " + roomId;
        log.info(message);

        // if the objectives has been confirmed, operation will fail
        if (succeed) {
            sendSuccessMessage(replyTo, roomId, message, "objective");
            // Broadcast add objective to all other users
            ResponseMessage responseMessage = new ResponseMessage(HttpStatus.OK.getCode(), "add objective", objectivesDto, null);
            messagingTemplate.convertAndSend(StaticData.getRoomTopicChanel(roomId), responseMessage);
        } else {
            sendErrorMessage(replyTo, roomId, message, "objective", HttpStatus.BAD_REQUEST);
        }

    }

    @MessageMapping("/confirmObjectives/{roomId}/{roleName}")
    public void confirmObjectives(@DestinationVariable String roomId,
                                  @DestinationVariable String roleName,
                                  @Header("reply-to") String replyTo) {

        if(!roomService.roomExists(roomId) || !roomService.roleExists(roomId, roleName)) {
            sendErrorMessage(replyTo, roomId, "Room does not exist", "confirm objectives", HttpStatus.NOT_FOUND);
            return;
        } else if (!roomService.roleExists(roomId, roleName)) {
            sendErrorMessage(replyTo, roomId, "Role not found", "confirm objectives", HttpStatus.NOT_FOUND);
            return;
        }

        try {
            gameService.confirmObjectives(roomId, roleName);
        } catch (GameNotFoundException e) {
            // The roomId is not correct
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "confirm objectives", e.getMessage());
        } catch (OperationNotAllowedException | RoleNotFoundException e) {
            // objectives already confirmed or roleName not correct
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "confirm objectives", e.getMessage());
        } catch (Exception e) {
            // other exceptions
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "confirm objectives", e.getMessage());
        }

        stompMessageUtil.broadcastToRoom(roomId, "confirm objectives", roleName);
    }

    @MessageMapping("/removeObjective/{roomId}")
    public void handleRemoveObjective(@Payload SetObjectivesDto objectivesDto,
                                      @DestinationVariable String roomId,
                                      @Header("reply-to") String replyTo) throws Exception {
        String roleName = objectivesDto.getRoleName();

        if(!roomService.roomExists(roomId) || !roomService.roleExists(roomId, roleName)) {
            sendErrorMessage(replyTo, roomId, "Room does not exist", "objective", HttpStatus.NOT_FOUND);
            return;
        } else if (!roomService.roleExists(roomId, roleName)) {
            sendErrorMessage(replyTo, roomId, "Role not found", "objective", HttpStatus.NOT_FOUND);
            return;
        }

        boolean succeed = roomService.updateObjectives(objectivesDto, roomId, Role::removeObjective, "removed");
        String message = succeed ? "Objective has been removed successfully for role " + roleName + " in room " + roomId :
                "Objective not removed: the objectives have been confirmed for role " + roleName + " in room " + roomId;
        log.info(message);

        // if the objectives has been confirmed, operation will fail
        if (succeed) {
            sendSuccessMessage(replyTo, roomId, message, "objective");
            // Broadcast remove objective to all other users
            ResponseMessage responseMessage = new ResponseMessage(HttpStatus.OK.getCode(), "remove objective", objectivesDto, null);
            messagingTemplate.convertAndSend(StaticData.getRoomTopicChanel(roomId), responseMessage);
        } else {
            sendErrorMessage(replyTo, roomId, message, "objective", HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/getHistory/{roomId}")
    public ResponseEntity<GameHistoryDto> getGameHistory(@PathVariable String roomId){
        if (!roomService.roomExists(roomId)) {
            return ResponseEntity.notFound().build();
        }

        try {
            GameHistoryDto gameHistory = gameService.getGameHistory(roomId);
            return ResponseEntity.ok(gameHistory);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * send error message
     */
    private void sendErrorMessage(String replyTo, String roomId, String reason, String type,HttpStatus status) {
        log.debug(type + ": " + reason);
        messagingTemplate.convertAndSend(replyTo,
                new ResponseMessage(status.getCode(), type, roomId, reason));
    }

    /**
     * send suc message
     */
    private void sendSuccessMessage(String replyTo, String roomId, String message, String type) {
        messagingTemplate.convertAndSend(replyTo,
                new ResponseMessage(HttpStatus.OK.getCode(), type, roomId, message));
    }

    /**
     * Get all the data needed for reconnecting
     * @param roomId: room ID of the game
     * @param username: username of the player
     * @return all the data required
     */
    @GetMapping("/{roomId}/{username}")
    public ResponseEntity<SynDataDto> getReconnectData(@PathVariable String roomId,@PathVariable String username) {
        if (!roomService.roomExists(roomId)) {
            return ResponseEntity.notFound().build();
        }

        try {
            SynDataDto synData = gameService.getSynData(roomId, username);
            log.info("sync data: {}" ,synData.toString());
            return ResponseEntity.ok(synData);
        } catch (GameNotFoundException e) {
            log.error("Game not found for room: {}", roomId);
            return ResponseEntity.notFound().build();
        } catch (UserNotFoundException e) {
            log.error("User not found for room: {}", roomId);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Internal server error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

}


