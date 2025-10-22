package com.example.des.controller;

import cn.hutool.core.bean.BeanUtil;
import com.example.des.enums.VoteEnum;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.Game;
import com.example.des.models.dto.NegotiateDto;
import com.example.des.models.dto.VoteDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.vo.NegotiationResultVo;
import com.example.des.models.vo.VoteResultVo;
import com.example.des.models.vo.VoteVo;
import com.example.des.services.GameService;
import com.example.des.services.VoteService;
import com.example.des.util.StompMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/vote")
public class VoteController {

    private final StompMessageUtil stompMessageUtil;
    private final VoteService voteService;
    private final GameService gameService;

    public VoteController(StompMessageUtil stompMessageUtil, VoteService voteService, GameService gameService) {
        this.stompMessageUtil = stompMessageUtil;
        this.voteService = voteService;
        this.gameService = gameService;
    }


    @MessageMapping("/vote/{roomId}")
    public void vote(@Payload VoteDto voteDto,
                     @DestinationVariable String roomId,
                     @Header("reply-to") String replyTo) {
        log.debug("vote called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "vote", "Game not found for room: " + roomId);
            return;
        }

        // set voteEnum
        VoteEnum voteEnum = voteDto.isSupportCurrent() ? VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT : VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT;

        try {
            // do vote
            int voteCount = voteService.voteFor(roomId, voteDto.getRoleName(), voteEnum);
            // suc message
            stompMessageUtil.replySuc(replyTo, "type", "You have " + voteCount + " votes");
            // broadcast via VO
            VoteVo voteVO = BeanUtil.toBean(voteDto, VoteVo.class);
            voteVO.setVoteCount(voteCount);
            log.info("{} has vote {} votes for {}", voteVO.getRoleName(), voteVO.getVoteCount(),
                    voteVO.isSupport()? VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT:VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT);
            stompMessageUtil.broadcastToRoom(roomId, "vote", voteDto);

        } catch (GameNotFoundException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "vote", e.getMessage());
        } catch (RoleNotFoundException | OperationNotAllowedException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "vote", e.getMessage());
        } catch (Exception e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "vote", e.getMessage());
        }

    }

    @MessageMapping("/finishVote/{roomId}")
    public void finishVote(@DestinationVariable String roomId,
                     @Header("reply-to") String replyTo) {
        log.debug("finish vote called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "finishVote", "Game not found for room: " + roomId);
            return;
        }

        // do finish vote
        try {
            VoteResultVo voteResultVo = voteService.finishVote(roomId);
            // return message
            stompMessageUtil.replySuc(replyTo, "finishVote", null);
            // broadcast
            log.info("Vote result for room {} is {}", roomId, voteResultVo);
            stompMessageUtil.broadcastToRoom(roomId, "finishVote", voteResultVo);

        } catch (GameNotFoundException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "finishVote", e.getMessage());
        } catch (OperationNotAllowedException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "finishVote", e.getMessage());
        } catch (Exception e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "finishVote", e.getMessage());
        }

    }

    @MessageMapping("/negotiate/{roomId}")
    public void negotiate(@Payload NegotiateDto negotiateDto,
                          @DestinationVariable String roomId,
                          @Header("reply-to") String replyTo) {
        log.info("negotiate called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "vote", "Game not found for room: " + roomId);
            return;
        }

        // negotiation target is correct
        if (!gameService.validNegotiation(roomId, negotiateDto)) {
            log.info("Negotiation target is not correct");
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "negotiate", "Negotiation target is not correct");
            return;
        }

        try {
            // do serve and broadcast dto
            voteService.negotiate(roomId, negotiateDto.getRoleName(), negotiateDto.getTarget(), negotiateDto.isAgree());
            stompMessageUtil.replySuc(replyTo, "negotiate", null);
            stompMessageUtil.broadcastToRoom(roomId, "negotiate", negotiateDto);
        } catch (GameNotFoundException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "negotiate", e.getMessage());
        } catch (RoleNotFoundException | OperationNotAllowedException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "negotiate", e.getMessage());
        } catch (Exception e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "negotiate", e.getMessage());
        }
    }

    @MessageMapping("/continueNegotiate/{roomId}")
    public void continueNegotiate(@DestinationVariable String roomId,
                                  @Header("reply-to") String replyTo) {
        log.info("continue negotiate called for room: {}", roomId);

        // room id is valid
        if (!gameService.isValidGame(roomId)) {
            log.warn("Game not found for room: {}", roomId);
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "continueNegotiate", "Game not found for room: " + roomId);
            return;
        }

        try {
            NegotiationResultVo negotiationResultVo = voteService.continueNegotiation(roomId);
            log.info("negotiation result view object: {}", negotiationResultVo);
            // return message
            stompMessageUtil.replySuc(replyTo, "continueNegotiate", null);
            // broadcast
            stompMessageUtil.broadcastToRoom(roomId, "continueNegotiate", negotiationResultVo);
        } catch (GameNotFoundException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "continueNegotiate", e.getMessage());
        } catch (OperationNotAllowedException e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.BAD_REQUEST, "continueNegotiate", e.getMessage());
        } catch (Exception e) {
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "continueNegotiate", e.getMessage());
        }

    }

    /**
     * This is only for test!
     */
    @PutMapping("/negotiationTarget/{roomId}/{negotiationTarget}")
    public ResponseEntity<Boolean> setNegotiationTarget(@PathVariable String roomId, @PathVariable String negotiationTarget) {
        log.info("Set negotiation target");
        // room id is valid
        if (!gameService.isValidGame((roomId))) {
            return ResponseEntity.notFound().build();
        }

        Game gameContext = gameService.getGameContext(roomId);

        VoteEnum voteEnum;
        try {
            voteEnum = VoteEnum.fromCandidate(negotiationTarget);
        } catch (IllegalArgumentException e) {
            voteEnum = null; // 或者 null，看你逻辑
        }

        if (voteEnum == null) {
            return ResponseEntity.badRequest().build();
        } else {
            gameContext.setCurrentNegotiatingTarget(voteEnum);
            log.info("Set negotiation target: " + gameContext.getCurrentNegotiatingTarget().getCandidate());
            return ResponseEntity.ok(true);
        }
    }

}
