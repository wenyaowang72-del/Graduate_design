package com.example.des;

import com.example.des.models.Room;
import com.example.des.models.dto.ChatMessageDto;
import com.example.des.services.impl.ChatServiceImpl;
import com.example.des.util.RedisService;
import com.example.des.util.StaticData;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    @Mock
    private RedisService redisService;

    @InjectMocks
    private ChatServiceImpl chatServiceImpl;

    private Room room;
    private String roomId;
    private String channelId;

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setId("room1");
        roomId = room.getId();
        channelId = "channel1";
    }

    // Test handling of Redis exceptions
    @Test
    void testGetChatHistoryWithRedisException() {
        String key = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId;

        // Simulate Redis service throwing an exception
        when(redisService.getAllHash(key)).thenThrow(new RuntimeException("Redis connection failed"));

        // Verify the exception is propagated correctly
        Exception exception = assertThrows(RuntimeException.class, () -> {
            chatServiceImpl.getChatHistory(roomId, channelId);
        });

        assertTrue(exception.getMessage().contains("Redis connection failed"));
        verify(redisService, times(1)).getAllHash(key);
    }

    // Test with empty string parameters
    @Test
    void testGetChatHistoryWithEmptyStringParameters() {
        String emptyRoomId = "";
        String emptyChannelId = "";
        String expectedKey = StaticData.ROOM_PREFIX + emptyRoomId + ":" + StaticData.CHANNEL_PREFIX + emptyChannelId;

        Map<String, String> mockHistory = new HashMap<>();
        mockHistory.put("key1", "value1");

        when(redisService.getAllHash(expectedKey)).thenReturn(mockHistory);

        List<String> history = chatServiceImpl.getChatHistory(emptyRoomId, emptyChannelId);

        assertNotNull(history);
        assertEquals(1, history.size());
        assertTrue(history.contains("value1"));

        verify(redisService, times(1)).getAllHash(expectedKey);
    }

    // Test handling of special characters in IDs
    @Test
    void testGetChatHistoryWithSpecialCharacters() {
        String specialRoomId = "room!@#$%";
        String specialChannelId = "chan&*()";
        String expectedKey = StaticData.ROOM_PREFIX + specialRoomId + ":" + StaticData.CHANNEL_PREFIX + specialChannelId;

        Map<String, String> mockHistory = new HashMap<>();
        mockHistory.put("key1", "value1");

        when(redisService.getAllHash(expectedKey)).thenReturn(mockHistory);

        List<String> history = chatServiceImpl.getChatHistory(specialRoomId, specialChannelId);

        assertNotNull(history);
        assertEquals(1, history.size());

        verify(redisService, times(1)).getAllHash(expectedKey);
    }

    // Test with a large data set
    @Test
    void testGetChatHistoryWithLargeDataSet() {
        String key = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId;
        Map<String, String> mockHistory = new HashMap<>();

        // Simulate 1000 chat entries
        for (int i = 0; i < 1000; i++) {
            mockHistory.put(UUID.randomUUID().toString(), "Message " + i);
        }

        when(redisService.getAllHash(key)).thenReturn(mockHistory);

        List<String> history = chatServiceImpl.getChatHistory(roomId, channelId);

        assertNotNull(history);
        assertEquals(1000, history.size());

        verify(redisService, times(1)).getAllHash(key);
    }

    // Test Redis exception during record storage
    @Test
    void testStoreChatHistoryWithRedisException() throws JsonProcessingException {
        ChatMessageDto message = new ChatMessageDto();
        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId;

        // Simulate Redis storage failure
        doThrow(new RuntimeException("Redis storage failed")).when(redisService).putHash(anyString(), anyString(), any());

        // Verify exception propagation
        Exception exception = assertThrows(RuntimeException.class, () -> {
            chatServiceImpl.storeChatHistory(roomId, channelId, message);
        });

        assertTrue(exception.getMessage().contains("Redis storage failed"));
        verify(redisService, times(1)).putHash(anyString(), anyString(), any());
    }

    // Test storing with empty string parameters
    @Test
    void testStoreChatHistoryWithEmptyStringParameters() throws JsonProcessingException {
        String emptyRoomId = "";
        String emptyChannelId = "";
        ChatMessageDto message = new ChatMessageDto();
        String expectedKey = StaticData.ROOM_PREFIX + emptyRoomId + ":" + StaticData.CHANNEL_PREFIX + emptyChannelId;

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);

        doNothing().when(redisService).putHash(anyString(), anyString(), any());

        chatServiceImpl.storeChatHistory(emptyRoomId, emptyChannelId, message);

        verify(redisService, times(1)).putHash(keyCaptor.capture(), anyString(), any());
        assertEquals(expectedKey, keyCaptor.getValue());
    }

    // Test retrieving a single message
    @Test
    void testGetChatHistorySingleMessage() {
        String key = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId;
        Map<String, String> mockHistory = new HashMap<>();
        String singleUUID = UUID.randomUUID().toString();
        String singleContent = "This is a single test message";
        mockHistory.put(singleUUID, singleContent);

        when(redisService.getAllHash(key)).thenReturn(mockHistory);

        List<String> history = chatServiceImpl.getChatHistory(roomId, channelId);

        assertNotNull(history);
        assertEquals(1, history.size(), "History should contain exactly one entry");
        assertEquals(singleContent, history.get(0), "Message content should match");

        verify(redisService, times(1)).getAllHash(key);
    }

    // Test storing a single message
    @Test
    void testStoreChatHistorySingleMessage() throws JsonProcessingException {
        ChatMessageDto message = new ChatMessageDto();
        // Assign unique properties to the message if setters are available

        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.CHANNEL_PREFIX + channelId;

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> uuidCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> messageCaptor = ArgumentCaptor.forClass(Object.class);

        doNothing().when(redisService).putHash(anyString(), anyString(), any());

        chatServiceImpl.storeChatHistory(roomId, channelId, message);

        verify(redisService, times(1)).putHash(keyCaptor.capture(), uuidCaptor.capture(), messageCaptor.capture());

        assertEquals(expectedKey, keyCaptor.getValue(), "The key should be constructed correctly");
        assertNotNull(uuidCaptor.getValue(), "Generated UUID should not be null");
        assertDoesNotThrow(() -> UUID.fromString(uuidCaptor.getValue()), "UUID format should be valid");
        assertEquals(message, messageCaptor.getValue(), "Stored message should match the input message");
    }
}
