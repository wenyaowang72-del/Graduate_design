package com.example.des.services;

import com.example.des.models.Role;
import com.example.des.models.dto.ChatMessageDto;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ChatService interface for managing chat messages in a game room.
 * It provides functionalities to send messages, retrieve chat history,
 * and clear chat data when a game session ends.
 */
public interface ChatService {

    /**
     * Retrieves the chat history for a given room and channel.
     * Returns a list of messages that have been exchanged in that channel.
     *
     * @param roomId    The unique identifier of the room.
     * @param channelId The unique identifier of the chat channel.
     * @return  a list of JSON strings, each representing a chat message;
     *          the list may be empty if no messages have been recorded.
     */
    List<String> getChatHistory(String roomId, String channelId);

    /**
     * Store each message with corresponding roomId and channelId for future retrieves the history
     *
     * @param roomId    The unique identifier of the room.
     * @param channelId The unique identifier of the chat channel.
     * */
    void storeChatHistory(String roomId, String channelId, ChatMessageDto message) throws JsonProcessingException;

    /**
     * Clears the chat history for the specified room.
     * This method is typically called when a game ends or a room is closed.
     *
     * @param roomId The unique identifier of the room to clear chat history for.
     */
    void clearChatHistory(String roomId);
}
