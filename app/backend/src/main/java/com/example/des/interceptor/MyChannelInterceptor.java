package com.example.des.interceptor;

import com.example.des.exceptions.GameNotFoundException;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.services.GameService;
import com.example.des.util.StaticData;
import com.example.des.util.StompMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

/**
 *
 **/

@Component
@Slf4j
public class MyChannelInterceptor implements ChannelInterceptor {

    private final GameService gameService;
    private final StompMessageUtil stompMessageUtil;

    public MyChannelInterceptor(GameService gameService, StompMessageUtil stompMessageUtil) {
        this.gameService = gameService;
        this.stompMessageUtil = stompMessageUtil;
    }

    /**
     * This preSend function check the messages before arrive the controller, its
     * aim to filter the messages sent at wrong state.
     *
     * @param message
     * @param channel
     * */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        log.debug("Access interceptor");

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        //
        if (StompCommand.SEND.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination == null) {
                return null;
            }
            if (destination.startsWith("/app/webrtc/")) {
                return message;
            }

            if (destination != null && destination.startsWith("/app/updateAction/")) {
                String roomId = destination.substring("/app/updateAction/".length());

                try {
                    if (!gameService.checkOperationIsValid(roomId, StaticData.ACTION_FORMATION)) {
                        //TODO: send error message to user and update current state

                        return null;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            if (destination != null && (destination.startsWith("/app/addArgument/") ||
                    destination.startsWith("/app/deleteArgument/"))) {

                String roomId = null;
                if (destination.startsWith("/app/addArgument/")) { //TODO:
                    roomId = destination.substring("/app/addArgument/".length());
                } else if (destination.startsWith("/app/deleteArgument/")) {
                    roomId = destination.substring("/app/deleteArgument/".length());
                }else if (destination.startsWith("/app/setValid/")) {
                    roomId = destination.substring("/app/setValid/".length());
                } else if (destination.startsWith("/app/calculateScore/")) {
                    roomId = destination.substring("/app/calculateScore/".length());
                    try {
                        if (!gameService.checkOperationIsValid(roomId, StaticData.CALCULATING_SCORE)) {
                            // TODO: send error message to user and update current state
                            return null;
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
                try {
                    boolean check=gameService.checkOperationIsValid(roomId, StaticData.FREE_ARGUMENTS);
                    System.out.println("check at MyChannelInterceptor: "+check);
                    if (!check) {
                        //TODO: send error message to user and update current state

                        return null;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else if ( destination.startsWith("/app/vote/" ) && blockVote(destination, accessor)) {
                return null;
            }
        }
        return message;
    }

    /**
     * determine if a vote message need to be blocked
     * @param destination: destination message mapping
     * @param accessor: header accessor
     * @return whether a vote message need to be blocked
     */
    private boolean blockVote(String destination, StompHeaderAccessor accessor) {
        String roomId = destination.substring("/app/vote/".length());
        boolean ifBlock = true;

        try {
            // if is not in voting phase, block
            ifBlock = !gameService.isVoting(roomId);
        } catch (GameNotFoundException e) {
            String replyTo = accessor.getFirstNativeHeader("reply-to");
            stompMessageUtil.replyErr(replyTo, HttpStatus.NOT_FOUND, "vote", e.getMessage());
        } catch (Exception e) {
            String replyTo = accessor.getFirstNativeHeader("reply-to");
            stompMessageUtil.replyErr(replyTo, HttpStatus.INTERNAL_SERVER_ERROR, "vote", e.getMessage());
        }

        // TODO: delete this in the last phase
        ifBlock = false;
        return ifBlock;
    }

}
