package com.example.des;

import com.example.des.enums.VoteEnum;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.UserNotFoundException;
import com.example.des.models.*;
import com.example.des.models.dto.NegotiateDto;
import com.example.des.models.dto.synchronizeData.SynDataDto;
import com.example.des.services.ActionService;
import com.example.des.services.ChatService;
import com.example.des.services.impl.GameServiceImpl;
import com.example.des.util.StaticData;
import com.example.des.util.TimerBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GameServiceTest {

    private ActionService mockActionService;
    private ChatService mockChatService;
    private TimerBuilder mockTimerBuilder;
    private GameServiceImpl gameService;

    private Room room;
    private Game game;

    @BeforeEach
    public void setUp() {
        mockActionService = mock(ActionService.class);
        mockChatService = mock(ChatService.class);
        mockTimerBuilder = mock(TimerBuilder.class);
        gameService = new GameServiceImpl(mockActionService, mockChatService, mockTimerBuilder);

        // Create test Room and Game objects
        room = new Room();
        String roomId = "testRoom";
        room.setId(roomId);

        Game.GameSettings settings = new Game.GameSettings(
                100,  // stateActionDuration
                100,  // argumentPhaseDuration
                100,  // electionPhaseDuration
                4     // numberOfRounds
        );
        game = new Game(room, settings);
    }

    // 1. Test isValidGame method
    @Test
    public void testIsValidGame() {
        String roomId = "testRoom";
        gameService.addGame(game);

        assertTrue(gameService.isValidGame(roomId));
        assertFalse(gameService.isValidGame("nonExistingRoom"));
    }

    

    // 3. Test finishTurn method - game not found
    @Test
    public void testFinishTurnGameNotFound() {
        String roomId = "nonExistingRoom";

        // Execute and verify exception
        Exception exception = assertThrows(Exception.class, () -> {
            gameService.finishTurn(roomId);
        });

        assertEquals("Game not found for room: " + roomId, exception.getMessage());
    }

    // 4. Test getCurrentTurnStatus method
    @Test
    public void testGetCurrentTurnStatus() throws Exception {
        String roomId = "testRoom";
        gameService.addGame(game);

        // Initial status should be ACTION_FORMATION
        assertEquals(StaticData.ACTION_FORMATION, gameService.getCurrentTurnStatus(roomId));

        // Test when game does not exist
        assertEquals(-1, gameService.getCurrentTurnStatus("nonExistingRoom"));
    }

    // 5. Test checkOperationIsValid method
    @Test
    public void testCheckOperationIsValid() throws Exception {
        String roomId = "testRoom";
        gameService.addGame(game);

        // Initial state should allow ACTION_FORMATION
        assertTrue(gameService.checkOperationIsValid(roomId, StaticData.ACTION_FORMATION));
        assertFalse(gameService.checkOperationIsValid(roomId, StaticData.FREE_ARGUMENTS));
    }

    // 6. Test isVoting method
    @Test
    public void testIsVoting() throws Exception {
        String roomId = "testRoom";
        gameService.addGame(game);

        // Initial state should not be voting phase
        assertFalse(gameService.isVoting(roomId));

        // Use reflection to set currentRound
        java.lang.reflect.Field roundField = Game.class.getDeclaredField("currentRound");
        roundField.setAccessible(true);
        roundField.set(game, game.getSettings().getNumberOfRounds() + 1);

        // Now should be voting phase
        assertTrue(gameService.isVoting(roomId));

        // Test when game does not exist
        assertThrows(GameNotFoundException.class, () -> {
            gameService.isVoting("nonExistingRoom");
        });
    }

    // 7. Test voteFinished method
    @Test
    public void testVoteFinished() throws Exception {
        String roomId = "testRoom";
        gameService.addGame(game);

        // Initial state should not be vote finished
        assertFalse(gameService.voteFinished(roomId));

        // Use reflection to set currentRound
        java.lang.reflect.Field roundField = Game.class.getDeclaredField("currentRound");
        roundField.setAccessible(true);
        roundField.set(game, game.getSettings().getNumberOfRounds() + 2);

        // Now vote should be finished
        assertTrue(gameService.voteFinished(roomId));

        // Test when game does not exist
        assertThrows(GameNotFoundException.class, () -> {
            gameService.voteFinished("nonExistingRoom");
        });
    }

    // 8. Updated getSynData method test
    @Test
    public void testGetSynData() throws Exception {
        String roomId = "testRoom";
        String username = "testPlayer";

        // Create player and set role and slot number
        Player player = new Player(username);
        player.setSlotNumber(0);

        Role role = new Role();
        role.setRoleName("TestRole");
        role.addPlayer(player);
        player.setRole(role);

        // Add player to room
        room.getRoleHolder().getRoleMap().put("TestRole", role);

        gameService.addGame(game);

        // Mock behaviors of ActionService and ChatService
        when(mockActionService.getActionsForCurrentRound(roomId)).thenReturn(new ArrayList<>());
        when(mockChatService.getChatHistory(roomId, StaticData.HASHED_PUBLIC_CHANNEL_ID)).thenReturn(new ArrayList<>());

        // Execute getSynData
        SynDataDto result = gameService.getSynData(roomId, username);

        // Verify results
        assertNotNull(result);
        assertNotNull(result.getPlayers());
        assertNotNull(result.getRoles());
        assertNotNull(result.getRoundState());
        assertNotNull(result.getChatMessages());
        assertNotNull(result.getVote());

        // Verify parameters passed
        verify(mockActionService, times(1)).getActionsForCurrentRound(roomId);
        verify(mockChatService, times(1)).getChatHistory(roomId, StaticData.HASHED_PUBLIC_CHANNEL_ID);

        // Test when user does not exist
        assertThrows(UserNotFoundException.class, () -> {
            gameService.getSynData(roomId, "unknownPlayer");
        });

        // Test when game does not exist
        assertThrows(GameNotFoundException.class, () -> {
            gameService.getSynData("nonExistingRoom", username);
        });
    }

    // 9. Test validNegotiation method
    @Test
    public void testValidNegotiation() {
        String roomId = "testRoom";
        gameService.addGame(game);

        // Set current negotiating target
        game.setCurrentNegotiatingTarget(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT);

        // Create valid negotiation request
        NegotiateDto validDto = new NegotiateDto();
        validDto.setTarget(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT.getCandidate());

        // Create invalid negotiation request
        NegotiateDto invalidDto = new NegotiateDto();
        invalidDto.setTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT.getCandidate());

        // Execute and verify
        assertTrue(gameService.validNegotiation(roomId, validDto));
        assertFalse(gameService.validNegotiation(roomId, invalidDto));

        // Test when current negotiating target is null
        game.setCurrentNegotiatingTarget(null);
        assertFalse(gameService.validNegotiation(roomId, validDto));
    }

    // 10. Boundary test - concurrent addGame
    @Test
    public void testConcurrentAddGame() throws InterruptedException {
        int threadCount = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        String roomId = "concurrentRoom";

        // Concurrently add games
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    Room concurrentRoom = new Room();
                    concurrentRoom.setId(roomId);

                    Game.GameSettings settings = new Game.GameSettings(
                            100 + index,  // slightly different settings per thread
                            100,
                            100,
                            4
                    );
                    Game concurrentGame = new Game(concurrentRoom, settings);

                    gameService.addGame(concurrentGame);
                } finally {
                    latch.countDown();
                }
            });
        }

        // Wait for all threads to finish
        latch.await();
        executorService.shutdown();

        // Verify game was added
        Game retrievedGame = gameService.getGameContext(roomId);
        assertNotNull(retrievedGame);
        // Due to non-deterministic thread execution order, we can only confirm that one game was successfully added
        assertTrue(retrievedGame.getSettings().getStateActionDuration() >= 100);
    }
}
