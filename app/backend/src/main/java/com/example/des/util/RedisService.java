package com.example.des.util;

import com.example.des.models.Action;
import com.example.des.models.dto.ActionDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.example.des.util.StaticData.*;

/**
 * Utility service for interacting with Redis, including storing and retrieving game-related data.
 */
@Component
public class RedisService {

    // The base timestamp for generating unique IDs
    private static final long BEGIN_TIMESTAMP = 1742052273;
    // The number of bits used for biasing the timestamp
    private static final short BIAS_BITS = 16;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Generates a globally unique room ID based on the current timestamp and an auto-incremented counter stored in Redis.
     *
     * @return a unique room ID encoded in Base64
     */
    public String nextRoomId() {
        // Get the current timestamp in seconds (UTC)
        LocalDateTime now = LocalDateTime.now();
        long newSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timestamp = newSecond - BEGIN_TIMESTAMP;

        // Generate a date-based key to track daily increments
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));

        // Retrieve and increment the counter from Redis
        long count = stringRedisTemplate.opsForValue().increment(
                ROOM_ID_PREFIX + ":" + date
        );

        // Combine timestamp and count, then encode in Base64
        return Base64.getEncoder().encodeToString(
                String.valueOf(timestamp << BIAS_BITS | count).getBytes()
        );
    }

    /**
     * Stores an object as a JSON string in a Redis hash.
     *
     * @param key      the Redis hash key
     * @param innerKey the field within the hash
     * @param data     the object to store
     * @throws JsonProcessingException if the object cannot be serialized to JSON
     */
    public void putHash(String key, String innerKey, Object data) throws JsonProcessingException {
        stringRedisTemplate.opsForHash().put(
                key, innerKey,
                objectMapper.writeValueAsString(data)
        );
    }

    /**
     * Retrieves a JSON string from a Redis hash.
     *
     * @param key      the Redis hash key
     * @param innerKey the field within the hash
     * @return the stored JSON string, or {@code null} if not found
     */
    public String getHash(String key, String innerKey) {
        return (String) stringRedisTemplate.opsForHash().get(key, innerKey);
    }

    /**
     * Retrieves multiple values from a Redis hash for a given collection of keys.
     *
     * @param key       the Redis hash key
     * @param innerKeys the collection of field names to retrieve
     * @return a list of retrieved values as strings, with {@code null} for any missing keys
     */
    public List<String> getMultiHash(String key, Collection<Object> innerKeys) {
        List<Object> result = stringRedisTemplate.opsForHash().multiGet(key, innerKeys);

        return result.stream()
                .map(obj -> obj != null ? obj.toString() : null)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all key-value pairs from a Redis hash stored under the specified key.
     *
     * @param key the Redis hash key to retrieve entries from
     * @return a map containing all field-value pairs as strings;
     *         an empty map if the key does not exist or has no entries
     */
    public Map<String, String> getAllHash(String key) {
        Map<Object, Object> rawMap = stringRedisTemplate.opsForHash().entries(key);

        return rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().toString()
                ));
    }

    public Map<String, String> getAllHashClean(String key) {
        // 从 Redis 中获取原始 Hash 数据
        Map<Object, Object> rawMap = stringRedisTemplate.opsForHash().entries(key);
        Map<String, String> cleanMap = new HashMap<>();

        for (Map.Entry<Object, Object> entry : rawMap.entrySet()) {
            String rawValue = entry.getValue().toString();
            String cleanedValue = rawValue;
            try {
                cleanedValue = objectMapper.readValue(rawValue, String.class);
            } catch (Exception e) {
                if (rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
                    cleanedValue = rawValue.substring(1, rawValue.length() - 1);
                }
            }
            cleanMap.put(entry.getKey().toString(), cleanedValue);
        }
        return cleanMap;
    }
}

