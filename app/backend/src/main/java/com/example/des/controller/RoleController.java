package com.example.des.controller;

import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.dto.AddFaceDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.vo.FaceResultVo;
import com.example.des.services.GameService;
import com.example.des.services.RoleService;
import com.example.des.util.StompMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/role")
public class RoleController {

    private final StompMessageUtil stompMessageUtil;
    private final RoleService roleService;
    private final GameService gameService;

    @Autowired
    public RoleController(StompMessageUtil stompMessageUtil, RoleService roleService, GameService gameService) {
        this.stompMessageUtil = stompMessageUtil;
        this.roleService = roleService;
        this.gameService = gameService;
    }


    @MessageMapping("addFace/{roomId}")
    public void addFace(@Payload AddFaceDto addFaceDto,
                        @DestinationVariable String roomId,
                        @Header("reply-to") String replyTo) {
        log.debug("add face called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "addFace", "Game not found for room: " + roomId);
            return;
        }

        // do add face
        try {
            // game is in voting phase
            if (gameService.isVoting(roomId) || gameService.voteFinished(roomId)) {
                stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST,"addFace",
                        "Game is already in voting phase");
                return;
            }

            FaceResultVo faceResultVO = addFaceDto.isSmileFace() ?
                    roleService.addSmileFace(roomId, addFaceDto.getRoleName()) :
                    roleService.addSadFace(roomId, addFaceDto.getRoleName());

            // broadcast and return
            stompMessageUtil.broadcastToRoom(roomId, "addFace", faceResultVO);
            stompMessageUtil.replySuc(replyTo, "addFace", faceResultVO.toString());
        } catch (Exception e) {
            // Internal Error
            handleError(replyTo, e);
        }
    }

    @GetMapping("/faces/{roomId}/{roleName}")
    public ResponseEntity<FaceResultVo> getFaces(@PathVariable String roomId, @PathVariable String roleName) {
        log.debug("add face called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            return ResponseEntity.notFound().build();
        }

        try {
            FaceResultVo faceResultVo = roleService.getFaces(roomId, roleName);

            //return result
            return ResponseEntity.ok().body(faceResultVo);
        } catch (Exception e) {
            return handleError(e);
        }
    }

    // Helper method to handle different errors, this one is for stomp message
    private void handleError(String replyTo, Exception e) {
        if (e instanceof GameNotFoundException) {
            log.warn("Game Not Found: {}", e.getMessage());
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "addFace", e.getMessage());
        } else if (e instanceof RoleNotFoundException) {
            log.warn("Role Not Found: {}", e.getMessage());
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "addFace", e.getMessage());
        } else {
            log.error("Internal Server Error: {}", e.getMessage());
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "addFace", "Unexpected error occurred.");
        }
    }

    // Helper method to handle different errors, this one is for rest request
    private ResponseEntity<FaceResultVo> handleError(Exception e) {
        if (e instanceof GameNotFoundException) {
            log.warn("Game Not Found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } else if (e instanceof RoleNotFoundException) {
            log.warn("Role Not Found: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } else {
            log.error("Internal Server Error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
