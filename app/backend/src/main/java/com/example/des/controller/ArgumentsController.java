package com.example.des.controller;

import cn.hutool.core.bean.BeanUtil;
import com.example.des.models.*;
import com.example.des.models.dto.*;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.models.vo.ScoreResultVo;
import com.example.des.services.ActionService;
import com.example.des.services.GameService;
import com.example.des.util.StaticData;
import com.example.des.util.TimerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@Slf4j
@RequestMapping("/argument")
public class ArgumentsController {
    private final GameService gameService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ActionService actionService;
    @Autowired
    public ArgumentsController(GameService gameService, SimpMessagingTemplate messagingTemplate,ActionService actionService) {
        this.gameService = gameService;
        this.messagingTemplate = messagingTemplate;
        this.actionService = actionService;
    }

    /**
     * Send ActionDto，including actionDescription pros/cons（arguments）。
     * According to roomId roleName，
     * Adding new Action from roundTurnActions in Game
     * Then adding all argument to that action
     */
    @MessageMapping("/addArgument/{roomId}")
    public void addArgument(@Payload ArgumentDto argumentDto,
                             @DestinationVariable String roomId,
                             @Header("reply-to") String replyTo) throws Exception {
        log.debug("setArguments called for roomId: {}", roomId);
        System.out.println("Argument controller - addArgument: 0, reply" + argumentDto + "to" + replyTo + "roomId" + roomId);

        if (!gameService.isValidGame(roomId)) {
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "setArguments", roomId, "Room does not exist"));
            System.out.println("Argument controller - addArgument: 0.1, room does not exist");
            return;
        }
        System.out.println("Argument controller - addArgument: 0.5, check game status");

        // Check current game status
        if (!gameService.checkOperationIsValid(roomId, StaticData.FREE_ARGUMENTS)) {//TODO: 6
            log.debug("Current status is not stating arguments");
            System.out.println("Argument controller - addArgument: 0.6, current status is not stating arguments");

            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.FORBIDDEN.getCode(), "setArguments", roomId,
                            "Current status is not sending arguments state"));
            return;
        }
        System.out.println("Argument controller - addArgument: 0.7, check game status success");

        // convert argumentsDto to model and add it into current action
        Argument argument = BeanUtil.toBean(argumentDto, Argument.class);
        // the rest of the information will be set inside the following method
        System.out.println("Argument controller - addArgument: 1, convert to model" + argument);
        actionService.addArgumentForRoom(roomId, argument);

        System.out.println("Argument controller - addArgument: 1, send to room" + roomId );
        messagingTemplate.convertAndSend("/topic/room/" + roomId,
                new ResponseMessage(HttpStatus.OK.getCode(), "setArguments", argumentDto, "Action and arguments added successfully"));


    }
    /**
     * delete argument
     */
    @MessageMapping("/deleteArgument/{roomId}")
    public void deleteArgument(@Payload ArgumentDto argumentDto,
                                @DestinationVariable String roomId,
                                @Header("reply-to") String replyTo) throws Exception {
        log.debug("deleteArguments called for room: {}", roomId);
        System.out.println("Argument controller - deleteArgument: 0, reply" + argumentDto + "to" + replyTo);
        if (!gameService.isValidGame(roomId)) {
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "deleteArguments", roomId, "Room does not exist"));
            return;
        }

        // convert argumentsDto to model and add it into current action
        Argument argument = BeanUtil.toBean(argumentDto, Argument.class);
        // the rest of the information will be set inside the following method
        actionService.removeArgumentForRoom(roomId, argument);
        System.out.println("Argument controller - deleteArgument: 1,remove success");
        // submit the description
        System.out.println("Argument controller - deleteArgument: 2, send to room " + roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId,
                new ResponseMessage(HttpStatus.OK.getCode(), "deleteArguments", argumentDto.getDescription(), "Argument deleted successfully"));
    }
    @MessageMapping("/setValid/{roomId}")
    public void setValid(@Payload updateArgumentDto updateArgumentDto,
                                @DestinationVariable String roomId,
                                @Header("reply-to") String replyTo) throws Exception {
        log.debug("updateArguments called for room: {}", roomId);
        if (!gameService.isValidGame(roomId)) {
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "updateArguments", roomId, "Room does not exist"));
            return;
        }
        actionService.updateArgumentForRoom(updateArgumentDto.getDescription(),updateArgumentDto.isValid(),roomId);
        messagingTemplate.convertAndSend(replyTo,
                new ResponseMessage(HttpStatus.OK.getCode(), "updateArguments", updateArgumentDto, "Update successfully"));
    }
    /**
     * search the arguments for the specified round and role
     */
    @GetMapping("/{roomId}/current")
    public ResponseEntity<?> getArguments(@PathVariable String roomId) {
        log.debug("getArguments called for room: {}", roomId);
        if (!gameService.isValidGame(roomId)) {
            String errorMsg = "No game found";
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }

        Set<Argument> currentArguments = actionService.getCurrentArguments(roomId);
        if (currentArguments == null ) {
            String errorMsg = "No arguments found for current round ";
            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
        }
        return ResponseEntity.ok(currentArguments);
    }

    /**
     * calculate in game service and return ScoreResponseDto
     */
    @MessageMapping("/calculateScore/{roomId}")
    public void calculateScore(@DestinationVariable String roomId,
                         @Header("reply-to") String replyTo) throws Exception {
        log.info("calculateScore called for room: {}", roomId);
        if (!gameService.isValidGame(roomId)) {
            messagingTemplate.convertAndSend(replyTo,
                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "calculateScore", roomId, "Room does not exist"));
            System.out.println("Argument controller - addArgument: 0.1, room does not exist");
            return;
        }

        ScoreResultVo resultVo = actionService.calculateScore(roomId);
        log.info("------------- sending:");
        messagingTemplate.convertAndSend("/topic/room/" + roomId,
                new ResponseMessage(HttpStatus.OK.getCode(), "calculateScore", resultVo, "Calculating successfully"));

    }


}
