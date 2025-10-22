package com.example.des.controller;

import com.example.des.models.dto.ChatMessageDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.services.ChatService;
import com.example.des.services.GameService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@Slf4j
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final GameService gameService;

    @Autowired
    public ChatController(GameService gameService, ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
        this.gameService = gameService;
    }

    @MessageMapping("/chat/{roomId}/{channelId}")
    public void chat(@Payload ChatMessageDto message, @DestinationVariable String roomId, @DestinationVariable String channelId) throws Exception {

        String sender = message.getSender();
        String notification = "A message from player " + sender;

        log.info("Sending message: " + notification);
        // Broadcast this message to all user within the channel
        ResponseMessage responseMessage = new ResponseMessage(HttpStatus.OK.getCode(), "chat", message, notification);
        messagingTemplate.convertAndSend("/topic/chat/" + roomId + "/" + channelId, responseMessage);

        // Store this message in redis
        chatService.storeChatHistory(roomId, channelId, message);
    }

    @GetMapping("/history/{roomId}/{channelId}")
    public ResponseEntity<List<String>> getHistory(@PathVariable String roomId, @PathVariable String channelId) throws Exception {

        // Check if the room exist
        if (gameService.getGameContext(roomId) == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .body(chatService.getChatHistory(roomId, channelId));
    }
}
