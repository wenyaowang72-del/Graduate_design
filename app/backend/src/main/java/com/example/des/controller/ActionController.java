package com.example.des.controller;

import com.example.des.models.Action;
import com.example.des.models.dto.ActionDto;
import com.example.des.models.dto.ConfirmActionDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.models.vo.TurnResultVo;
import com.example.des.services.ActionService;
import com.example.des.services.GameService;
import com.example.des.util.StaticData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@Slf4j
@RequestMapping("/action")
public class ActionController {

    private final ActionService actionService;
    private final GameService gameService;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ActionController(ActionService actionService,
                            GameService gameService,
                            SimpMessagingTemplate messagingTemplate) {
        this.actionService = actionService;
        this.gameService = gameService;
        this.messagingTemplate = messagingTemplate;
    }


    /**
     * Updates the action (description, success flag, etc.) of the current turn for a specific room and role.
     * The front-end sends an ActionDto containing the new action data, which is passed to the ActionService
     * to update the in-memory data (Game.currentAction).
     *
     * @param actionDto the action data (description, issuccess, etc.) from the front-end
     * @param roomId    the ID of the room
     * @param replyTo   the destination to which the response should be sent
     */
    @MessageMapping("/updateAction/{roomId}")
    public void updateAction(@Payload ActionDto actionDto,
                             @DestinationVariable String roomId,
                             @Header("reply-to") String replyTo) {
        log.info("updateAction called for room: {}", roomId);

        // Get Game context
        if (!gameService.isValidGame(roomId)) {
            log.debug("Game not found for room: {}", roomId);
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "updateAction", roomId,
                            "Game not found for room: " + roomId));
            return;
        }
        try {
            // Call Service to add action
            actionService.addAction(roomId, actionDto);

            // Send OK message on success
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.OK.getCode(), "updateAction", roomId,
                            "Action added successfully."));

            // Broadcast to all members in the room
            messagingTemplate.convertAndSend("/topic/room/" + roomId,
                    new ResponseMessage(HttpStatus.OK.getCode(), "actionAdded", actionDto,
                            "Action added successfully."));
        } catch (Exception e) {
            log.error("Error adding action for room: {}, error: {}", roomId, e.getMessage());
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.getCode(), "updateAction", roomId,
                            "Error adding action: " + e.getMessage()));
        }
    }



    /**
     * Retrieves the current action for a given game room.
     *
     * @param roomId The unique identifier of the game room.
     * @return The current action if found, otherwise a 404 response.
     */
    @GetMapping("/{roomId}/current")
    private ResponseEntity<?> getCurrentAction(@PathVariable String roomId) {
        log.debug("getCurrentAction called for room: {}", roomId);

        // Check if the game exists
        if (!gameService.isValidGame(roomId)) {
            String errorMsg = "No game found";
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }

        // Retrieve the current action of the game
        Action currentAction = actionService.getCurrentAction(roomId);
        if (currentAction == null) {
            String errorMsg = "No action found for the current turn";
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }

        return ResponseEntity.ok(currentAction);
    }

    /**
     * Retrieves a historical action for a specific round and turn in a given game room.
     *
     * @param roomId The unique identifier of the game room.
     * @param round  The round number in the game history.
     * @param turn   The turn identifier within the specified round.
     * @return The historical action as a JSON string if found, otherwise a 404 response.
     */
    @GetMapping("/{roomId}/history/{round}/{turn}")
    private ResponseEntity<?> getHistoryAction(@PathVariable String roomId,
                                               @PathVariable int round,
                                               @PathVariable String turn) {
        log.debug("getHistoryAction called for room: {}", roomId);

        // Check if the game exists
        if (!gameService.isValidGame(roomId)) {
            String errorMsg = "No game found";
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }

        // Retrieve the action history for the specified round and turn
        String actionJson = actionService.getActionJson(roomId, round, turn);
        if (actionJson == null || actionJson.isBlank()) {
            String errorMsg = "No action found for round " + round + ", turn " + turn;
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }

        return ResponseEntity.ok(actionJson);
    }


    /**
     * Completes the current turn, transfers the current action data from heap memory to Redis through Service.
     * The frontend sends a message to the path: /finishTurn/{roomId}/{role}
     */
    @MessageMapping("/finishTurn/{roomId}/{role}")
    public void finishTurn(@DestinationVariable String roomId,
                           @DestinationVariable String role,
                           @Header("reply-to") String replyTo) {
        log.info("finishTurn called for room: {}, role: {}", roomId, role);
        if (!gameService.isValidGame(roomId)) {
            log.debug("Game not found for room: {}", roomId);
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "finishTurn", roomId,
                            "Game not found for room: " + roomId));
            return;
        }

        try {
            // if the game is in voting phase
            if (gameService.isVoting(roomId)) {
                messagingTemplate.convertAndSend(replyTo,
                        new ResponseMessage(HttpStatus.BAD_REQUEST.getCode(), "finishTurn", roomId,
                                "Cannot finish turn: the game is in voting phase"));
                return;
            }

            // Check if the current status is CALCULATING_SCORE phase
            int currentStatus = gameService.getCurrentTurnStatus(roomId);
            if (currentStatus != StaticData.CALCULATING_SCORE) { // FREE_ARGUMENTS
                messagingTemplate.convertAndSend(replyTo,
                        new ResponseMessage(HttpStatus.BAD_REQUEST.getCode(), "finishTurn", roomId,
                                "Cannot finish turn: game is not in CALCULATING_SCORE phase"));
                return;
            }


            // Call finishTurn method
            boolean operationSuccess = gameService.finishTurn(roomId);

            if (operationSuccess) {
                // Get current action information
                Action currentAction = actionService.getCurrentAction(roomId);

                // Create VO object
                TurnResultVo resultVO = gameService.getTurnAndRound(roomId);

                // Return result to requester
                messagingTemplate.convertAndSend(replyTo,
                        new ResponseMessage(HttpStatus.OK.getCode(), "finishTurn", null, null));

                // Broadcast result to all players
                messagingTemplate.convertAndSend("/topic/room/" + roomId,
                        new ResponseMessage(HttpStatus.OK.getCode(), "finishTurn", resultVO,
                                "Turn finished for " + role + "."));

                if (gameService.isVoting(roomId)) {
                    // TODO: notify frontEnd to proceed to voting phase
                    messagingTemplate.convertAndSend("/topic/room/" + roomId,
                            new ResponseMessage(HttpStatus.OK.getCode(), "voting", null,
                                    "Last turn finished, Voting begins "));
                } else {

                }
            } else {
                messagingTemplate.convertAndSend(replyTo,
                        new ResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.getCode(), "finishTurn", roomId,
                                "Failed to finish turn"));
            }
        } catch (Exception e) {
            log.error("Error finishing turn for room: {}, role: {}, error: {}", roomId, role, e.getMessage());
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.getCode(), "finishTurn", roomId,
                            "Error finishing turn: " + e.getMessage()));
        }
    }
}