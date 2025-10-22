package com.example.des;

import com.example.des.models.Player;
import com.example.des.models.Role;
import com.example.des.util.RedisService;
import com.example.des.util.StaticData;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class RedisTemplateTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RedisService redisService;

    private static final ObjectMapper mapper = new ObjectMapper();

    // Original test method 1 - Testing basic serialization and deserialization (added assertions to make it more effective)
    @Test
    void contextLoads() throws JsonProcessingException {
        // Manual Serialization
        Player noah = new Player("noah");
        String s = mapper.writeValueAsString(noah);
        redisTemplate.opsForValue().set("player:200", s);

        // Deserialization
        String s1 = redisTemplate.opsForValue().get("player:200");
        Player player = mapper.readValue(s1, Player.class);

        // Add verification assertions
        assertEquals("noah", player.getName());
        assertFalse(player.isLeader());
        assertNull(player.getRole());
    }

    // Original test method 2 - Testing nextRoomId (improved naming and added assertions)
    @Test
    void testBasicNextRoomId() {
        String s = redisService.nextRoomId();
        assertNotNull(s);
        assertTrue(s.length() > 0);
    }

    /* --- Player Serialization/Deserialization Tests --- */

    // Complex object test
    @Test
    void testComplexPlayerSerialization() throws JsonProcessingException {
        // Create Player object with full properties
        Role role = new Role();
        Player player = new Player("testPlayer");
        player.setRole(role);
        player.setLeader(true);
        player.setSlotNumber(5);

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:complex", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:complex");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertEquals("testPlayer", deserializedPlayer.getName());
        assertTrue(deserializedPlayer.isLeader());
        assertEquals(Integer.valueOf(5), deserializedPlayer.getSlotNumber());
    }

    // Null value test
    @Test
    void testNullValueHandling() throws JsonProcessingException {
        // Create Player with null property
        Player player = new Player(null);

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:null", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:null");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertNull(deserializedPlayer.getName());
    }

    // Additional: Empty string test (distinct from null)
    @Test
    void testEmptyStringHandling() throws JsonProcessingException {
        // Create Player with empty string name
        Player player = new Player("");

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:empty", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:empty");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertNotNull(deserializedPlayer.getName());
        assertEquals("", deserializedPlayer.getName());
    }

    // Additional: Whitespace-only string test
    @Test
    void testWhitespaceStringHandling() throws JsonProcessingException {
        // Create Player with whitespace-only name
        Player player = new Player("   ");

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:whitespace", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:whitespace");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertEquals("   ", deserializedPlayer.getName());
    }

    // Special characters test
    @Test
    void testSpecialCharactersHandling() throws JsonProcessingException {
        // Player with special characters
        Player player = new Player("Special@#$%^&*()_+{}|:\"<>?/.,;'[]\\Characters");

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:special", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:special");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertEquals("Special@#$%^&*()_+{}|:\"<>?/.,;'[]\\Characters", deserializedPlayer.getName());
    }

    // Additional: Very long string boundary test
    @Test
    void testVeryLongStringHandling() throws JsonProcessingException {
        // Create a very long string (more than 1024 characters)
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            longName.append((char)('a' + (i % 26)));
        }

        Player player = new Player(longName.toString());

        // Serialization
        String serialized = mapper.writeValueAsString(player);
        redisTemplate.opsForValue().set("player:verylong", serialized);

        // Deserialization
        String retrieved = redisTemplate.opsForValue().get("player:verylong");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertEquals(longName.toString(), deserializedPlayer.getName());
        assertEquals(1100, deserializedPlayer.getName().length());
    }

    /* --- Redis Hash Operation Tests --- */

    // Basic putHash and getHash test
    @Test
    void testPutAndGetHash() throws JsonProcessingException {
        // Prepare test data
        Player player = new Player("hashTest");

        // Store using putHash
        redisService.putHash("players", "player1", player);

        // Retrieve using getHash
        String retrieved = redisService.getHash("players", "player1");
        Player deserializedPlayer = mapper.readValue(retrieved, Player.class);

        // Verification
        assertEquals("hashTest", deserializedPlayer.getName());
    }

    // Additional: putHash test with non-object types (number types)
    @Test
    void testPutHashWithPrimitives() throws JsonProcessingException {
        // Store different primitive type values
        redisService.putHash("primitives", "intValue", 123);
        redisService.putHash("primitives", "doubleValue", 123.45);
        redisService.putHash("primitives", "booleanValue", true);

        // Retrieve and verify
        String intRetrieved = redisService.getHash("primitives", "intValue");
        String doubleRetrieved = redisService.getHash("primitives", "doubleValue");
        String boolRetrieved = redisService.getHash("primitives", "booleanValue");

        assertEquals("123", mapper.readValue(intRetrieved, Integer.class).toString());
        assertEquals("123.45", mapper.readValue(doubleRetrieved, Double.class).toString());
        assertEquals("true", mapper.readValue(boolRetrieved, Boolean.class).toString());
    }

    // Additional: Nested object test
    @Test
    void testPutHashWithNestedObjects() throws JsonProcessingException {
        // Create nested object
        Map<String, Object> nestedMap = new HashMap<>();
        nestedMap.put("name", "nestedName");
        nestedMap.put("value", 42);
        nestedMap.put("active", true);

        // Store nested object
        redisService.putHash("nested", "complexObject", nestedMap);

        // Retrieve and verify
        String retrieved = redisService.getHash("nested", "complexObject");

        @SuppressWarnings("unchecked")
        Map<String, Object> deserializedMap = mapper.readValue(retrieved, Map.class);

        assertEquals("nestedName", deserializedMap.get("name"));
        assertEquals(42, ((Number)deserializedMap.get("value")).intValue());
        assertEquals(true, deserializedMap.get("active"));
    }

    // Additional: getHash with non-existent key in real environment
    @Test
    void testGetHashNonExistentKey() {
        String result = redisService.getHash("nonexistent:hash", "field");
        assertNull(result);
    }

    // getMultiHash test
    @Test
    void testGetMultiHash() throws JsonProcessingException {
        // Prepare test data
        redisService.putHash("multitest", "key1", "value1");
        redisService.putHash("multitest", "key2", "value2");
        redisService.putHash("multitest", "key3", "value3");

        // Retrieve multiple values using getMultiHash
        List<String> values = redisService.getMultiHash("multitest",
                Arrays.asList("key1", "key2", "key3", "nonexistent"));

        // Verification
        assertEquals(4, values.size());
        assertTrue(values.get(0).contains("value1"));
        assertTrue(values.get(1).contains("value2"));
        assertTrue(values.get(2).contains("value3"));
        assertNull(values.get(3)); // Non-existent key should return null
    }

    // Additional: Test with all keys non-existent
    @Test
    void testGetMultiHashAllNonExistent() {
        List<String> values = redisService.getMultiHash("nonexistent:hash",
                Arrays.asList("key1", "key2", "key3"));

        assertEquals(3, values.size());
        assertNull(values.get(0));
        assertNull(values.get(1));
        assertNull(values.get(2));
    }

    // Additional: Empty list parameter test
    @Test
    void testGetMultiHashEmptyList() {
        List<String> values = redisService.getMultiHash("multitest", Collections.emptyList());

        assertTrue(values.isEmpty());
    }

    // Additional: Null parameter test (may need to modify expected results based on actual implementation)
    @Test
    void testGetMultiHashNullList() {
        // Note: This test may fail, depending on whether redisService implementation defensively checks for null
        // If implementation does not allow null, then a NullPointerException should be expected
        assertThrows(NullPointerException.class, () -> {
            redisService.getMultiHash("multitest", null);
        });
    }

    // Additional: Boundary test with large number of elements
    @Test
    void testGetMultiHashLargeList() throws JsonProcessingException {
        // Prepare 100 key-value pairs
        for (int i = 0; i < 100; i++) {
            redisService.putHash("largehash", "key" + i, "value" + i);
        }

        // Create a list with 100 keys
        List<Object> keys = IntStream.range(0, 100)
                .mapToObj(i -> "key" + i)
                .collect(Collectors.toList());

        // Retrieve multiple values
        List<String> values = redisService.getMultiHash("largehash", keys);

        // Verification
        assertEquals(100, values.size());
        for (int i = 0; i < 100; i++) {
            assertTrue(values.get(i).contains("value" + i));
        }
    }

    // getAllHash test
    @Test
    void testGetAllHash() throws JsonProcessingException {
        // Prepare test data
        redisService.putHash("allhash", "key1", "value1");
        redisService.putHash("allhash", "key2", "value2");

        // Retrieve all key-value pairs using getAllHash
        Map<String, String> allEntries = redisService.getAllHash("allhash");

        // Verification
        assertEquals(2, allEntries.size());
        assertTrue(allEntries.get("key1").contains("value1"));
        assertTrue(allEntries.get("key2").contains("value2"));
    }

    // Additional: Test retrieving empty hash
    @Test
    void testGetAllHashEmpty() {
        // Call getAllHash on a non-existent key
        Map<String, String> allEntries = redisService.getAllHash("nonexistent:hash");

        // Verify returns empty Map not null
        assertNotNull(allEntries);
        assertTrue(allEntries.isEmpty());
    }

    // getAllHashClean test
    @Test
    void testGetAllHashClean() throws JsonProcessingException {
        // Prepare test data
        redisService.putHash("cleanhash", "key1", "value1");
        redisService.putHash("cleanhash", "key2", 123);

        // Retrieve cleaned key-value pairs using getAllHashClean
        Map<String, String> cleanEntries = redisService.getAllHashClean("cleanhash");

        // Verification
        assertEquals(2, cleanEntries.size());
        assertEquals("value1", cleanEntries.get("key1")); // Should have removed quotes
        assertTrue(cleanEntries.containsKey("key2"));
    }

    // Additional: Complex nested JSON test
    @Test
    void testGetAllHashCleanWithNestedJSON() throws JsonProcessingException {
        // Create nested object
        Map<String, Object> nestedMap = new HashMap<>();
        nestedMap.put("name", "complex");
        nestedMap.put("values", Arrays.asList(1, 2, 3));
        nestedMap.put("nested", Collections.singletonMap("key", "value"));

        // Store complex object
        redisService.putHash("complexhash", "complex1", nestedMap);

        // Retrieve cleaned results
        Map<String, String> cleanEntries = redisService.getAllHashClean("complexhash");

        // Verification (specific expected results depend on getAllHashClean implementation)
        assertNotNull(cleanEntries.get("complex1"));
    }

    // Additional: Boolean values and array types test
    @Test
    void testGetAllHashCleanWithBooleanAndArray() throws JsonProcessingException {
        // Store boolean values and arrays
        redisService.putHash("typeshash", "boolean", true);
        redisService.putHash("typeshash", "array", new int[]{1, 2, 3});

        // Retrieve cleaned results
        Map<String, String> cleanEntries = redisService.getAllHashClean("typeshash");

        // Verification (specific expected results depend on getAllHashClean implementation)
        assertNotNull(cleanEntries.get("boolean"));
        assertNotNull(cleanEntries.get("array"));
    }

    /* --- nextRoomId Tests --- */

    // Basic uniqueness test
    @Test
    void testNextRoomIdUniqueness() {
        // Generate multiple IDs and verify uniqueness
        Set<String> roomIds = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String id = redisService.nextRoomId();
            assertFalse(roomIds.contains(id), "Room ID should be unique");
            roomIds.add(id);
        }
    }

    // Additional: Boundary test for single call and multiple calls
    @Test
    void testNextRoomIdBoundary() {
        // Single call
        String singleId = redisService.nextRoomId();
        assertNotNull(singleId);
        assertTrue(singleId.length() > 0);

        // Multiple consecutive calls (verify no internal state issues)
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            ids.add(redisService.nextRoomId());
        }

        assertEquals(1000, ids.size(), "Should generate 1000 unique IDs");
    }
}