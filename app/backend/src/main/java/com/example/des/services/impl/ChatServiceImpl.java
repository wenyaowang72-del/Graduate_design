package com.example.des.services.impl;

import com.example.des.models.dto.ChatMessageDto;
import com.example.des.services.ChatService;
import com.example.des.util.RedisService;
import com.example.des.util.StaticData;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * ChatService handles the public, within team and team-to-team
 * channels within a game. Receiving the message with channelID and
 * broadcasting to corresponding users.
 */

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    RedisService redisService;

    @Override
    public List<String> getChatHistory(String roomId, String channelId) {

        Map<String, String> history = redisService.getAllHash(
                StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId
        );

        System.out.println("History: " + history);

        return history.values().stream().toList();
    }

    @Override
    public void storeChatHistory(String roomId, String channelId, ChatMessageDto message) throws JsonProcessingException {
        UUID uuid = UUID.randomUUID();

        redisService.putHash(
                StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId,
                uuid.toString(),
                message
                );
        System.out.println("UUID: " + uuid + ". Message: " + message);
    }

    @Override
    public void clearChatHistory(String roomId) {

    }
}
