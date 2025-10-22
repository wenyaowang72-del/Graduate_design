package com.example.des;

import com.example.des.models.*;
import com.example.des.models.dto.ActionDto;
import com.example.des.models.vo.ScoreResultVo;
import com.example.des.services.GameService;
import com.example.des.services.impl.ActionServiceImpl;
import com.example.des.util.RedisService;
import com.example.des.util.RoleHolder;
import com.example.des.util.StaticData;
import com.example.des.util.TimerBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ActionServiceTest {

    @InjectMocks
    private ActionServiceImpl actionService;

    @Mock
    private RedisService redisService;

    @Mock
    private RoleHolder roleHolder;

    @Mock
    private GameService gameService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private TimerBuilder timerBuilder;

    private final static String roomId = "123";
    private final static int round = 1;
    private final static String role = "Russia";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // test1: test storeAction method
    @Test
    public void testStoreAction() throws Exception {
        Action action = new Action();
        actionService.storeAction(roomId, round, role, action);

        verify(redisService).putHash("room123:round1:", "Russia", action);
    }

    // test2: test getAction method
    @Test
    public void testGetAction() {
        // Expected key
        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + round + ":";

        // Mock the behavior of redisService to return a predefined JSON string
        when(redisService.getHash(expectedKey, role)).thenReturn("someJsonString");

        String result = actionService.getActionJson(roomId, round, role);

        // Assert that the returned value is as expected
        assertEquals("someJsonString", result);
        verify(redisService).getHash(expectedKey, role);
    }

    // test3: test getActionByRound method
    @Test
    public void testGetActionByRound() {
        Map<String, Role> roleMap = new HashMap<>();
        when(roleHolder.getRoleMap()).thenReturn(roleMap);

        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + round + ":";

        List<String> expectedActions = List.of("{action1}", "{action2}");
        when(redisService.getMultiHash(eq(expectedKey), eq(new ArrayList<>(roleMap.keySet()))))
                .thenReturn(expectedActions);

        List<String> result = actionService.getActionJsonsByRound(roomId, round);

        assertEquals(expectedActions, result);
    }

    // test4: updateAction method - success update
    @Test
    public void testUpdateAction_SuccessfullyUpdate() throws Exception {
        // Create a mock ActionDto
        ActionDto dto = new ActionDto();
        dto.setActionDescription("Testing Action Service...");

        // Mock Game object and GameService
        Game mockGame = mock(Game.class);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        Action mockAction = mock(Action.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getGameLock()).thenReturn(mockLock);
        when(mockGame.getTurnStatus()).thenReturn(0); // 假设0是ACTION_FORMATION状态
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getActionDescription()).thenReturn(null); // 模拟首次添加action

        // Act
        actionService.addAction(roomId, dto);

        // Assert
        verify(mockGame).updateCurrentAction("Testing Action Service...");
        verify(mockGame).confirmAction(); // 首次添加action应该调用confirmAction
        verify(timerBuilder).setArgumentTimer(mockGame); // 首次添加应该设置定时器
    }

    // test5: test updateAction method - Game not found
    @Test
    public void testUpdateAction_GameNotFound() throws Exception {
        ActionDto dto = new ActionDto();

        // Simulate game not found
        when(gameService.getGameContext(roomId)).thenReturn(null);

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            actionService.addAction(roomId, dto);
        });

        // Check exception message
        assertTrue(exception.getMessage().contains("Game not found for room: " + roomId));
    }

    // test6: test addArgumentForRoom method
    @Test
    public void testAddArgumentForRoom() throws Exception {
        Argument argument = new Argument();

        // Mock Game and Turn
        Game mockGame = mock(Game.class);
        Game.Turn mockTurn = mock(Game.Turn.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentRound()).thenReturn(round);
        when(mockGame.getCurrentTurn()).thenReturn(mockTurn);
        when(mockTurn.getRoleName()).thenReturn(role);

        // Act
        actionService.addArgumentForRoom(roomId, argument);

        // Assert: the argument should have updated round and role
        assertEquals(round, argument.getRound());
        assertEquals(role, argument.getRole());

        // Verify that game.addArgument() is called once with this argument
        verify(mockGame).addArgument(argument);
    }

    // test7: test removeArgumentForRoom method
    @Test
    public void testRemoveArgumentForRoom() throws Exception {
        Argument argument = new Argument();

        // Mock Game and gameService
        Game mockGame = mock(Game.class);
        when(gameService.getGameContext(roomId)).thenReturn(mockGame);

        // Act
        actionService.removeArgumentForRoom(roomId, argument);

        // Assert: make sure removeArgument is called with the correct argument
        verify(mockGame).removeArgument(argument);
    }

    // test8: test getCurrentAction method - Game is Null
    @Test
    public void testGetCurrentActionWhenGameIsNull() {
        // Equivalence class: when gameService returns null, getCurrentAction should return null.
        when(gameService.getGameContext(roomId)).thenReturn(null);

        Action actualAction = actionService.getCurrentAction(roomId);
        assertNull(actualAction, "When gameService returns null, getCurrentAction should return null");
    }

    // test9: getCurrentArguments method - Game is empty
    @Test
    public void testGetCurrentArgumentsWhenGameIsNull() {
        // Equivalence class: when gameService returns null, getCurrentArguments should return null.
        when(gameService.getGameContext(roomId)).thenReturn(null);

        Set<Argument> actualArguments = actionService.getCurrentArguments(roomId);
        assertNull(actualArguments, "When gameService returns null, getCurrentArguments should return null");
    }

    // test10: updateAction method - Empty Description
    @Test
    public void testUpdateActionEmptyDescription() throws Exception {
        // Approach 1: use a mock object instead of a real object
        Room dummyRoom = mock(Room.class);
        Game.GameSettings settings = new Game.GameSettings(60, 30, 30, 3);

        Game game = mock(Game.class);
        Action mockAction = new Action();
        ReentrantLock mockLock = mock(ReentrantLock.class);

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.getGameLock()).thenReturn(mockLock);
        when(game.getTurnStatus()).thenReturn(0); // ACTION_FORMATION phase
        when(game.getCurrentAction()).thenReturn(mockAction);

        ActionDto dto = new ActionDto();
        dto.setActionDescription(""); // Boundary value: empty string

        // Execute
        actionService.addAction(roomId, dto);

        // Verify
        verify(game).updateCurrentAction("");
    }

    // test11: getActionJsonsByRound method - Empty roleMap
    @Test
    public void testGetActionJsonsByRoundWithEmptyRoleMap() {
        // When roleHolder returns an empty map, the keys list should be empty
        when(roleHolder.getRoleMap()).thenReturn(new HashMap<>());
        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + round + ":";

        // Simulate redisService returning an empty list when given an empty keys list
        when(redisService.getMultiHash(eq(expectedKey), eq(new ArrayList<>()))).thenReturn(new ArrayList<>());

        List<String> result = actionService.getActionJsonsByRound(roomId, round);
        assertNotNull(result, "The returned list should not be null");
        assertEquals(0, result.size(), "When roleHolder is empty, getActionJsonsByRound should return an empty list");
    }

    // test12: storeAction method - Boundary round values
    @Test
    public void testStoreActionWithBoundaryRoundValues() throws Exception {
        // Boundary value: round = 0
        Action action0 = new Action();
        actionService.storeAction(roomId, 0, role, action0);
        String expectedKey0 = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + 0 + ":";
        verify(redisService).putHash(expectedKey0, role, action0);

        // Boundary value: round = -1 (implementation should still call redisService)
        Action actionNeg = new Action();
        actionService.storeAction(roomId, -1, role, actionNeg);
        String expectedKeyNeg = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + (-1) + ":";
        verify(redisService).putHash(expectedKeyNeg, role, actionNeg);
    }

    // test13: getCurrentArguments method - multiple elements
    @Test
    public void testGetCurrentArgumentsMultipleElements() {
        // Valid case: current action contains multiple Argument objects
        Room dummyRoom = mock(Room.class);
        Game.GameSettings settings = new Game.GameSettings(60, 30, 30, 3);
        Game game = new Game(dummyRoom, settings);

        // Ensure the arguments set is initially empty
        game.getCurrentAction().getArguments().clear();

        // Add multiple arguments to the current action
        Argument arg1 = new Argument();
        Argument arg2 = new Argument();
        game.getCurrentAction().addArgument(arg1);
        game.getCurrentAction().addArgument(arg2);

        when(gameService.getGameContext(roomId)).thenReturn(game);

        Set<Argument> actualArguments = actionService.getCurrentArguments(roomId);
        assertNotNull(actualArguments, "The returned arguments set should not be null");
        assertEquals(2, actualArguments.size(), "The arguments set should contain 2 elements");
        assertTrue(actualArguments.contains(arg1), "The arguments set should contain arg1");
        assertTrue(actualArguments.contains(arg2), "The arguments set should contain arg2");
    }

    // test14: addAction method - game state is not ACTION_FORMATION
    @Test
    public void testAddAction_InvalidGameState() throws Exception {
        // Create ActionDto
        ActionDto dto = new ActionDto();
        dto.setActionDescription("Test action");

        // Mock game object
        Game mockGame = mock(Game.class);
        ReentrantLock mockLock = mock(ReentrantLock.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getGameLock()).thenReturn(mockLock);
        when(mockGame.getTurnStatus()).thenReturn(1); // Assume 1 is ARGUMENT_FORMATION

        // Execute and verify exception
        Exception exception = assertThrows(Exception.class, () -> {
            actionService.addAction(roomId, dto);
        });

        assertTrue(exception.getMessage().contains("Cannot add action: game is not in ACTION_FORMATION phase"));

        // Verify lock operations
        verify(mockLock).lock();
        verify(mockLock).unlock();
    }

    // test15: addAction method - non-first action case
    @Test
    public void testAddAction_NotFirstAction() throws Exception {
        // Create ActionDto
        ActionDto dto = new ActionDto();
        dto.setActionDescription("Update action");

        // Mock game object
        Game mockGame = mock(Game.class);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        Action mockAction = mock(Action.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getGameLock()).thenReturn(mockLock);
        when(mockGame.getTurnStatus()).thenReturn(0); // ACTION_FORMATION phase
        when(mockGame.getCurrentAction()).thenReturn(mockAction);

        // Simulate non-empty action (with existing description)
        when(mockAction.getActionDescription()).thenReturn("Existing description");

        // Execute
        boolean result = actionService.addAction(roomId, dto);

        // Verify result
        assertFalse(result, "For a non-first action, the method should return false");
        verify(mockGame).updateCurrentAction("Update action");
        verify(mockGame, never()).confirmAction(); // Should not call confirmAction
        verify(timerBuilder, never()).setArgumentTimer(any()); // Should not set timer

        // Verify lock operations
        verify(mockLock).lock();
        verify(mockLock).unlock();
    }

    // test16: updateArgumentForRoom method
    @Test
    public void testUpdateArgumentForRoom() {
        // Prepare test data
        String description = "Test argument";
        boolean valid = true;

        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Create argument object
        Argument arg = new Argument();
        arg.setDescription(description);
        arg.setValid(false); // Initially false
        arguments.add(arg);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Execute
        actionService.updateArgumentForRoom(description, valid, roomId);

        // Verify
        assertTrue(arg.isValid(), "Argument should be updated to valid=true");
    }

    // test17: rollDice method
    @Test
    public void testRollDice() {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);

        // Execute
        List<Integer> diceResult = actionService.rollDice(roomId);

        // Verify
        assertNotNull(diceResult, "Dice result should not be null");
        assertEquals(2, diceResult.size(), "Should return 2 dice values");
        verify(mockAction).setDiceList(diceResult);

        // Verify dice value range
        for (Integer value : diceResult) {
            assertTrue(value >= 1 && value <= 6, "Dice value should be between 1 and 6");
        }
    }

    // test18: calculateScore method - normal case
    @Test
    public void testCalculateScore_Success() throws Exception {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Create supporting and opposing arguments
        Argument supportArg = new Argument();
        supportArg.setValid(true);
        supportArg.setSupport(true);

        Argument opposeArg = new Argument();
        opposeArg.setValid(true);
        opposeArg.setSupport(false);

        arguments.add(supportArg);
        arguments.add(opposeArg);

        // Mock dice results
        List<Integer> diceList = Arrays.asList(3, 4);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Spy and simulate rollDice
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(diceList).when(spyActionService).rollDice(roomId);

        // Execute
        ScoreResultVo result = spyActionService.calculateScore(roomId);

        // Verify
        assertNotNull(result, "Score result should not be null");
        assertEquals(1, result.getPros(), "Should have 1 valid supporting argument");
        assertEquals(1, result.getCons(), "Should have 1 valid opposing argument");
        assertEquals(7, result.getDiceSum(), "Dice sum should be 7");
        assertEquals(7, result.getTotalScore(), "Score should be 7 (1-1+7)");
        verify(mockAction).setTotalScore(7);
    }

    // test19: calculateScore method - empty arguments
    @Test
    public void testCalculateScore_EmptyArguments() {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(Collections.emptySet());

        // Spy and simulate rollDice
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(Arrays.asList(3, 4)).when(spyActionService).rollDice(roomId);

        // Execute and verify exception
        Exception exception = assertThrows(Exception.class, () -> {
            spyActionService.calculateScore(roomId);
        });

        assertTrue(exception.getMessage().contains("Oops! the action is empty"));
    }

    // test20: calculateScore method - empty dice
    @Test
    public void testCalculateScore_EmptyDice() {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Add an argument
        Argument arg = new Argument();
        arguments.add(arg);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Spy and simulate rollDice returning empty list
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(Collections.emptyList()).when(spyActionService).rollDice(roomId);

        // Execute and verify exception
        Exception exception = assertThrows(Exception.class, () -> {
            spyActionService.calculateScore(roomId);
        });

        assertTrue(exception.getMessage().contains("Oops! the dice is empty"));
    }

    // test21: getActionsForCurrentRound method - simplified version
    @Test
    public void testGetActionsForCurrentRound() throws JsonProcessingException {
        // Mock game object
        Game mockGame = mock(Game.class);
        Game.Turn mockTurn = mock(Game.Turn.class);
        Action currentAction = new Action();

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentRound()).thenReturn(round);
        when(mockGame.getCurrentTurn()).thenReturn(mockTurn);
        when(mockTurn.getRoleNum()).thenReturn(3);
        when(mockGame.getCurrentAction()).thenReturn(currentAction);

        // Since Turn.getInstanceByNum is a static method and hard to mock, a simplified test is used here
        // Simulate return value of actionService.getActionJson
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn("json1").when(spyActionService).getActionJson(eq(roomId), eq(round), anyString());

        // Simulate return values of objectMapper.readValue
        Action mockAction1 = mock(Action.class);
        Action mockAction2 = mock(Action.class);
        when(objectMapper.readValue(anyString(), eq(Action.class))).thenReturn(mockAction1, mockAction2);

        // Execute
        List<Action> result = spyActionService.getActionsForCurrentRound(roomId);

        // Verify
        assertNotNull(result, "Result should not be null");
        assertEquals(4, result.size(), "Should return 3 actions (2 past + current)");
        assertSame(currentAction, result.get(3), "Last action should be current action");
    }

    // test22: getActionJson method - action does not exist
    @Test
    public void testGetActionJson_NotExist() {
        // Simulate Redis returning null
        when(redisService.getHash(anyString(), eq(role))).thenReturn(null);

        // Execute
        String result = actionService.getActionJson(roomId, round, role);

        // Verify
        assertNull(result, "Should return null for non-existent action");
    }

    // test22: storeAction method - serialization exception
    @Test
    public void testStoreAction_JsonException() throws JsonProcessingException {
        // Create action
        Action action = new Action();

        // Simulate serialization exception
        doThrow(new JsonProcessingException("Serialization failed") {})
                .when(redisService).putHash(anyString(), eq(role), eq(action));

        // Execute and verify exception
        assertThrows(JsonProcessingException.class, () -> {
            actionService.storeAction(roomId, round, role, action);
        });
    }

    // 1. Null parameter handling tests
    @Test
    public void testAddAction_NullParameters() throws Exception {
        // Test when actionDto is null
        assertThrows(Exception.class, () -> { actionService.addAction(roomId, null); });

        // Test when roomId is null
        assertThrows(Exception.class, () -> { actionService.addAction(null, new ActionDto()); });
    }

    @Test
    public void testStoreAction_NullParameters() throws JsonProcessingException {
        // Test when action is null
        actionService.storeAction(roomId, round, role, null);
        verify(redisService).putHash(anyString(), eq(role), eq(null));

        // Commented out code also needs fixing if it should throw or not
    }

    @Test
    public void testGetActionJson_NullParameters() {
        // Test when roomId is null
        String result1 = actionService.getActionJson(null, round, role);
        assertNull(result1, "Should return null for null roomId");

        // Test when role is null
        String result2 = actionService.getActionJson(roomId, round, null);
        assertNull(result2, "Should return null for null role");
    }

    // 2. Non-empty role map test
    @Test
    public void testGetActionJsonsByRound_NonEmptyRoleMap() {
        // Create a map containing multiple roles
        Map<String, Role> roleMap = new HashMap<>();
        roleMap.put("Russia", new Role());
        roleMap.put("USA", new Role());
        roleMap.put("China", new Role());

        when(roleHolder.getRoleMap()).thenReturn(roleMap);

        String expectedKey = StaticData.ROOM_PREFIX + roomId + ":" + StaticData.ROUND_PREFIX + round + ":";

        // Simulate redisService.getMultiHash returning multiple results
        List<String> expectedActions = Arrays.asList(
                "{\"actionDescription\":\"Action 1\"}",
                "{\"actionDescription\":\"Action 2\"}",
                "{\"actionDescription\":\"Action 3\"}"
        );

        when(redisService.getMultiHash(eq(expectedKey), anyList())).thenReturn(expectedActions);

        // Execute
        List<String> result = actionService.getActionJsonsByRound(roomId, round);

        // Verify
        assertEquals(3, result.size(), "Should return actions for all roles");
        assertEquals(expectedActions, result, "Should return the correct actions");

        // Verify that the parameters passed to redisService include all roles
        verify(redisService).getMultiHash(eq(expectedKey), argThat(list ->
                list.size() == 3 &&
                        list.contains("Russia") &&
                        list.contains("USA") &&
                        list.contains("China")
        ));
    }

    // 3. No matching update test
    @Test
    public void testUpdateArgumentForRoom_NoMatchingDescription() {
        // Prepare test data
        String description = "Test argument";
        String nonMatchingDescription = "Non-matching description";
        boolean valid = true;

        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Create argument object
        Argument arg = new Argument();
        arg.setDescription(description);
        arg.setValid(false); // Initially false
        arguments.add(arg);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Execute - use non-matching description
        actionService.updateArgumentForRoom(nonMatchingDescription, valid, roomId);

        // Verify that the argument was not modified
        assertFalse(arg.isValid(), "Argument should NOT be updated when description doesn't match");
    }

    // 4. Deserialization exception test
    @Test
    public void testGetActionsForCurrentRound_DeserializationException() throws JsonProcessingException {
        // Mock game object
        Game mockGame = mock(Game.class);
        Game.Turn mockTurn = mock(Game.Turn.class);
        Action currentAction = new Action();

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentRound()).thenReturn(round);
        when(mockGame.getCurrentTurn()).thenReturn(mockTurn);
        when(mockTurn.getRoleNum()).thenReturn(2);
        when(mockGame.getCurrentAction()).thenReturn(currentAction);

        // Simulate an incorrectly formatted JSON
        String invalidJson = "{invalid_json:";

        // Simulate getActionJson returning a malformed JSON
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(invalidJson).when(spyActionService).getActionJson(eq(roomId), eq(round), anyString());

        // Simulate deserialization failure
        when(objectMapper.readValue(eq(invalidJson), eq(Action.class)))
                .thenThrow(new JsonProcessingException("Invalid JSON") {});

        // Execute and verify exception
        assertThrows(JsonProcessingException.class, () -> {
            spyActionService.getActionsForCurrentRound(roomId);
        });
    }

    // 5. Special boundary test
    @Test
    public void testCalculateScore_MinimumDiceValues() throws Exception {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Create a supporting argument
        Argument supportArg = new Argument();
        supportArg.setValid(true); supportArg.setSupport(true);
        arguments.add(supportArg);

        // Minimum dice values: [1,1]
        List<Integer> diceList = Arrays.asList(1, 1);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Simulate rollDice method returning minimum values
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(diceList).when(spyActionService).rollDice(roomId);

        // Execute
        ScoreResultVo result = spyActionService.calculateScore(roomId);

        // Verify
        assertEquals(1, result.getPros(), "Should have 1 valid supporting argument");
        assertEquals(0, result.getCons(), "Should have 0 valid opposing arguments");
        assertEquals(2, result.getDiceSum(), "Dice sum should be 2");
        assertEquals(3, result.getTotalScore(), "Score should be 3 (1-0+2)");
    }

    @Test
    public void testCalculateScore_MaximumDiceValues() throws Exception {
        // Mock game object
        Game mockGame = mock(Game.class);
        Action mockAction = mock(Action.class);
        Set<Argument> arguments = new HashSet<>();

        // Create an opposing argument
        Argument opposeArg = new Argument();
        opposeArg.setValid(true); opposeArg.setSupport(false);
        arguments.add(opposeArg);

        // Maximum dice values: [6,6]
        List<Integer> diceList = Arrays.asList(6, 6);

        when(gameService.getGameContext(roomId)).thenReturn(mockGame);
        when(mockGame.getCurrentAction()).thenReturn(mockAction);
        when(mockAction.getArguments()).thenReturn(arguments);

        // Simulate rollDice method returning maximum values
        ActionServiceImpl spyActionService = spy(actionService);
        doReturn(diceList).when(spyActionService).rollDice(roomId);

        // Execute
        ScoreResultVo result = spyActionService.calculateScore(roomId);

        // Verify
        assertEquals(0, result.getPros(), "Should have 0 valid supporting arguments");
        assertEquals(1, result.getCons(), "Should have 1 valid opposing argument");
        assertEquals(12, result.getDiceSum(), "Dice sum should be 12");
        assertEquals(11, result.getTotalScore(), "Score should be 11 (0-1+12)");
    }
}
