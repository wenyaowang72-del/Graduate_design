package com.example.des.util;

import com.example.des.enums.TimeOutEnum;
import com.example.des.models.dto.ChatMessageDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import static com.example.des.util.StaticData.*;

/**
 * Utility class for sending STOMP messages via WebSocket using SimpMessagingTemplate.
 * Supports both targeted replies and topic-based broadcasts.
 */
@Component
public class StompMessageUtil {
    private final SimpMessagingTemplate messagingTemplate;

    public StompMessageUtil(@Lazy SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Sends a message to the given destination (if replyTo is not null or blank).
     * Commonly used for targeted replies via STOMP.
     *
     * @param replyTo the STOMP destination to reply to (e.g. /user/queue/reply)
     * @param rm the response message to send
     */
    public void replyIfRequired(String replyTo, ResponseMessage rm) {
        if (replyTo == null || replyTo.isBlank()) {
            return;
        }
        messagingTemplate.convertAndSend(replyTo, rm);
    }

    /**
     * Sends a success reply message with no body.
     *
     * @param replyTo the STOMP destination to reply to
     * @param type the message type or category
     * @param message a descriptive message string
     */
    public void replySuc(String replyTo, String type, String message) {
        replyIfRequired(replyTo, new ResponseMessage(HttpStatus.OK.getCode(), type, null, message));
    }

    /**
     * Sends a success reply message with an optional data body.
     *
     * @param replyTo the STOMP destination to reply to
     * @param type the message type or category
     * @param body the data object to include in the message body
     * @param message a descriptive message string
     */
    public void replySuc(String replyTo, String type, Object body, String message) {
        replyIfRequired(replyTo, new ResponseMessage(HttpStatus.OK.getCode(), type, body, message));
    }

    /**
     * Sends an error reply message with specified HTTP status and message.
     *
     * @param replyTo the STOMP destination to reply to
     * @param status the HTTP-like status to set in the response
     * @param type the message type or category
     * @param message an error message string
     */
    public void replyErr(String replyTo, HttpStatus status, String type, String message) {
        replyIfRequired(replyTo, new ResponseMessage(status.getCode(), type, null, message));
    }

    /**
     * Broadcasts a message to all clients in the specified room topic.
     *
     * @param roomId the room identifier
     * @param rm the response message to broadcast
     */
    public void broadcastToRoom(String roomId, ResponseMessage rm) {
        messagingTemplate.convertAndSend(getRoomTopicChanel(roomId), rm);
    }

    /**
     * Broadcasts a chat message to all clients in the specified chat channel.
     *
     * @param channelId the chat channel identifier
     * @param rm the response message to broadcast
     */
    public void broadcastChat(String channelId, ResponseMessage rm) {
        messagingTemplate.convertAndSend(getChatTopicChanel(channelId), rm);
    }

    /**
     * Broadcasts a message with specified type and data to the given room topic.
     *
     * @param roomId the room identifier
     * @param type the message type or category
     * @param data the payload to send
     */
    public void broadcastToRoom(String roomId, String type, Object data) {
        messagingTemplate.convertAndSend(getRoomTopicChanel(roomId),
                new ResponseMessage(null, type, data, null));
    }

    /**
     * Broadcasts a chat message DTO to the given chat topic using type "chat".
     *
     * @param channelId the chat channel identifier
     * @param data the chat message data
     */
    public void broadcastChat(String channelId, ChatMessageDto data) {
        messagingTemplate.convertAndSend(getChatTopicChanel(channelId),
                new ResponseMessage(null, "chat", data, null));
    }

    /**
     * Broadcast timeout message to a room topic
     * @param roomId the room identifier
     * @param timeOutEnum Enum indicates the type of timeout
     */
    public void timeOut(String roomId, TimeOutEnum timeOutEnum) {
        messagingTemplate.convertAndSend(getRoomTopicChanel(roomId),
                new ResponseMessage(null, "timeout", timeOutEnum.getType(), null));
    }
}
