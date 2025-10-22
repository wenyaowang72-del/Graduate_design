package com.example.des;

import com.example.des.enums.VoteEnum;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.Game;
import com.example.des.models.Role;
import com.example.des.models.Room;
import com.example.des.models.dto.GameSettingDto;
import com.example.des.models.vo.NegotiationResultVo;
import com.example.des.models.vo.VoteResultVo;
import com.example.des.services.GameService;
import com.example.des.services.RoomService;
import com.example.des.services.impl.VoteServiceImpl;
import com.example.des.util.RoleHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VoteServiceImplTest {

    @Mock
    private GameService gameService;
    @Mock
    private RoomService roomService;

    @InjectMocks
    private VoteServiceImpl voteService;

    private Game game;
    private Role role;
    private Room room;
    private RoleHolder roleHolder;

    @BeforeEach
    void setUp() {
        // Manually initialize Mockito annotations
        MockitoAnnotations.openMocks(this);

        // Create mock Game and Role objects
        game = mock(Game.class);
        role = mock(Role.class);
        room = mock(Room.class);
        roleHolder = mock(RoleHolder.class);


        // Set gameService behavior
        when(gameService.getGameContext("room1")).thenReturn(game);
        when(game.getRoom()).thenReturn(room);  // Assume Room is set and contains RoleHolder
        when(game.getRoom().getRoleHolder()).thenReturn(roleHolder);
        when(game.getRoom().getRoleHolder().getRole("role1")).thenReturn(role);
        when(game.getRoom().getRoleHolder().getRole("role1").getVoteTarget()).thenReturn(null);

    }

    @Test
    void testVoteFor_Success() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock role behavior
        when(role.getVoteTarget()).thenReturn(null);  // Ensure role hasn't voted yet
        when(role.getVotes()).thenReturn(0);  // Initial vote count is 0
        when(role.getVoteLock()).thenReturn(new Object());
        when(gameService.getGameContext("room1").isVotingPhase()).thenReturn(true);

        // Act
        int voteCount = voteService.voteFor(roomId, roleName, targetVote);

        // Assert
        assertEquals(0, voteCount);  // Vote count should be 0
        verify(role).setVoteTarget(targetVote);  // Verify if the vote target was set
    }

    @Test
    void testVoteFor_RoleAlreadyVoted() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock role behavior
        when(role.getVoteTarget()).thenReturn(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT);  // Role has already voted
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("Role role1 has already voted!", exception.getMessage());
    }

    @Test
    void testVoteFor_RoleNotFound() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "invalidRole";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock role doesn't exist
        when(game.getRoom().getRoleHolder().getRole(roleName)).thenReturn(null);
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert
        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("No such role in the game: " + roleName, exception.getMessage());
    }

    @Test
    void testFinishVote_Success() throws Exception {
        // Arrange
        String roomId = "room1";

        // Mock game is in voting phase
        when(game.isVotingPhase()).thenReturn(true);
        ReentrantLock lock = new ReentrantLock();
        when(game.getGameLock()).thenReturn(lock);
        when(role.getVoteLock()).thenReturn(new Object());

        Map<String, Integer> supportiveVotes = new HashMap<>();
        supportiveVotes.put("Russia", 8);
        supportiveVotes.put("Saudi Arabia", 5);

        VoteResultVo voteResultVo = new VoteResultVo();
        voteResultVo.setSupportive(supportiveVotes);
        voteResultVo.setUnSupportive(new HashMap<>());
        voteResultVo.setNeedNegotiation(false);
        voteResultVo.setFirstNegotiateTarget(null);

        when(gameService.getGameContext(roomId).getVoteResult()).thenReturn(voteResultVo);

        // Act
        voteService.finishVote(roomId);

        // Assert
        verify(game).finishVote();  // Verify finishVote() method was called
    }

    @Test
    void testFinishVote_GameNotFound() throws Exception {
        // Arrange
        String roomId = "room1";
        when(gameService.getGameContext(roomId)).thenReturn(null);  // Game not found
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert
        GameNotFoundException exception = assertThrows(GameNotFoundException.class, () -> {
            voteService.finishVote(roomId);
        });

        assertEquals("cannot find the game: " + roomId, exception.getMessage());
    }

    @Test
    void testFinishVote_OperationNotAllowedWhenNotInVotingPhase() throws Exception {
        // Arrange
        String roomId = "room1";
        when(game.isVotingPhase()).thenReturn(false);  // Game not in voting phase
        when(game.getGameLock()).thenReturn(new ReentrantLock());
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            voteService.finishVote(roomId);
        });

        assertEquals("The game " + roomId + " is not in voting phase! Cannot finish voting", exception.getMessage());
    }

    // Test 1: Invalid room ID
    @Test
    void testVoteFor_InvalidRoomId() {
        // Arrange
        String roomId = "invalidRoom";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock game doesn't exist
        when(gameService.getGameContext(roomId)).thenReturn(null);

        // Act & Assert
        GameNotFoundException exception = assertThrows(GameNotFoundException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("cannot find the game: " + roomId, exception.getMessage());
    }

    // Test 2: Attempting to vote when the game is not in voting phase
    @Test
    void testVoteFor_NotInVotingPhase() {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock game not in voting phase
        when(game.isVotingPhase()).thenReturn(false);
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("The game is not in voting phase!", exception.getMessage());
    }

    // Test 3: Testing different types of voting options
    @Test
    void testVoteFor_DifferentVoteTypes() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT;  // Use another enum value

        // Mock role behavior
        when(role.getVoteTarget()).thenReturn(null);
        when(role.getVotes()).thenReturn(0);
        when(role.getVoteLock()).thenReturn(new Object());
        when(game.isVotingPhase()).thenReturn(true);

        // Act
        int voteCount = voteService.voteFor(roomId, roleName, targetVote);

        // Assert
        assertEquals(0, voteCount);
        verify(role).setVoteTarget(targetVote);
    }

    // Test 4: Passing null as targetVote
    @Test
    void testVoteFor_NullVoteTarget() {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = null;

        when(role.getVoteLock()).thenReturn(new Object());
        when(game.isVotingPhase()).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("Vote target cannot be null", exception.getMessage());
    }

    // Test 5: Testing vote results that require negotiation
    @Test
    void testFinishVote_NeedNegotiation() throws Exception {
        // Arrange
        String roomId = "room1";

        // Mock game is in voting phase
        when(game.isVotingPhase()).thenReturn(true);
        ReentrantLock lock = new ReentrantLock();
        when(game.getGameLock()).thenReturn(lock);
        when(role.getVoteLock()).thenReturn(new Object());

        Map<String, Integer> supportiveVotes = new HashMap<>();
        supportiveVotes.put("Russia", 4);
        supportiveVotes.put("Saudi Arabia", 4);

        VoteResultVo voteResultVo = new VoteResultVo();
        voteResultVo.setSupportive(supportiveVotes);
        voteResultVo.setUnSupportive(new HashMap<>());
        voteResultVo.setNeedNegotiation(true);
        voteResultVo.setFirstNegotiateTarget("Russia");

        when(game.getVoteResult()).thenReturn(voteResultVo);
        // Update mock behavior to make test pass
        doNothing().when(game).beginNegotiation(any(VoteResultVo.class));
        when(game.getCurrentNegotiatingTarget()).thenReturn(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT);

        // Act
        voteService.finishVote(roomId);

        // Assert
        verify(game).finishVote();
        verify(game).beginNegotiation(any(VoteResultVo.class));
    }

    // Test 6: Case with no vote result
    @Test
    void testFinishVote_NoVoteResult() throws Exception {
        // Arrange
        String roomId = "room1";

        // Mock game is in voting phase but has no vote result
        when(game.isVotingPhase()).thenReturn(true);
        ReentrantLock lock = new ReentrantLock();
        when(game.getGameLock()).thenReturn(lock);
        when(role.getVoteLock()).thenReturn(new Object());
        when(game.getVoteResult()).thenReturn(null);

        // Act & Assert
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            voteService.finishVote(roomId);
        });
    }

    // Test 7: Vote count correctly incremented
    @Test
    void testVoteFor_VotesIncremented() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock role behavior
        when(role.getVoteTarget()).thenReturn(null);
        when(role.getVotes()).thenReturn(3);  // Assume already has 3 votes
        when(role.getVoteLock()).thenReturn(new Object());
        when(game.isVotingPhase()).thenReturn(true);

        // Act
        int voteCount = voteService.voteFor(roomId, roleName, targetVote);

        // Assert
        assertEquals(3, voteCount);  // Should return current vote count
        verify(role).setVoteTarget(targetVote);
    }


    // Empty/null room ID test
    @Test
    void testVoteFor_NullRoomId() {
        // Arrange
        String roomId = null;
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock game doesn't exist
        when(gameService.getGameContext(roomId)).thenReturn(null);

        // Act & Assert - Modified to expect GameNotFoundException
        GameNotFoundException exception = assertThrows(GameNotFoundException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("cannot find the game: " + roomId, exception.getMessage());
    }

    // Empty/null role name test:
    @Test
    void testVoteFor_NullRoleName() {
        // Arrange
        String roomId = "room1";
        String roleName = null;
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock
        when(game.getRoom().getRoleHolder().getRole(roleName)).thenReturn(null);
        when(role.getVoteLock()).thenReturn(new Object());

        // Act & Assert - Modified to expect RoleNotFoundException
        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class, () -> {
            voteService.voteFor(roomId, roleName, targetVote);
        });

        assertEquals("No such role in the game: " + roleName, exception.getMessage());
    }

    // Extreme vote weight test
    @Test
    void testVoteFor_ExtremeVoteWeight() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        VoteEnum targetVote = VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;

        // Mock role behavior
        when(role.getVoteTarget()).thenReturn(null);
        when(role.getVotes()).thenReturn(Integer.MAX_VALUE);
        when(role.getVoteLock()).thenReturn(new Object());
        when(game.isVotingPhase()).thenReturn(true);

        // Act
        int voteCount = voteService.voteFor(roomId, roleName, targetVote);

        // Assert
        assertEquals(Integer.MAX_VALUE, voteCount);
        verify(role).setVoteTarget(targetVote);
    }


    // Vote count equals 10 test
    @Test
    void testFinishVote_SupportiveEquals10() throws Exception {
        // Arrange
        String roomId = "room1";

        when(game.isVotingPhase()).thenReturn(true);
        when(game.getGameLock()).thenReturn(new ReentrantLock());
        when(role.getVoteLock()).thenReturn(new Object());

        Map<String, Integer> supportiveVotes = new HashMap<>();
        supportiveVotes.put("Russia", 5);
        supportiveVotes.put("Saudi Arabia", 5); // Total 10 votes

        VoteResultVo voteResultVo = new VoteResultVo();
        voteResultVo.setSupportive(supportiveVotes);
        voteResultVo.setUnSupportive(new HashMap<>());

        when(game.getVoteResult()).thenReturn(voteResultVo);

        // Act
        voteService.finishVote(roomId);

        // Assert
        verify(game).finishVote();
        verify(game).terminateGame();
    }

    // Vote count greater than 10 test
    @Test
    void testFinishVote_UnsupportiveGreaterThan10() throws Exception {
        // Arrange
        String roomId = "room1";

        when(game.isVotingPhase()).thenReturn(true);
        when(game.getGameLock()).thenReturn(new ReentrantLock());
        when(role.getVoteLock()).thenReturn(new Object());

        Map<String, Integer> supportiveVotes = new HashMap<>();
        supportiveVotes.put("Russia", 2);

        Map<String, Integer> unsupportiveVotes = new HashMap<>();
        unsupportiveVotes.put("New Thule", 6);
        unsupportiveVotes.put("Geert Wilders", 5); // Unsupportive total 11 votes

        VoteResultVo voteResultVo = new VoteResultVo();
        voteResultVo.setSupportive(supportiveVotes);
        voteResultVo.setUnSupportive(unsupportiveVotes);

        when(game.getVoteResult()).thenReturn(voteResultVo);

        // Act
        voteService.finishVote(roomId);

        // Assert
        verify(game).finishVote();
        verify(game).terminateGame();
    }

    // Unsupportive equals 10
    @Test
    void testFinishVote_UnsupportiveEquals10() throws Exception {
        // Arrange
        String roomId = "room1";

        when(game.isVotingPhase()).thenReturn(true);
        when(game.getGameLock()).thenReturn(new ReentrantLock());
        when(role.getVoteLock()).thenReturn(new Object());

        Map<String, Integer> supportiveVotes = new HashMap<>();
        supportiveVotes.put("Russia", 2);

        Map<String, Integer> unsupportiveVotes = new HashMap<>();
        unsupportiveVotes.put("New Thule", 6);
        unsupportiveVotes.put("Geert Wilders", 4); // Unsupportive exactly 10 votes

        VoteResultVo voteResultVo = new VoteResultVo();
        voteResultVo.setSupportive(supportiveVotes);
        voteResultVo.setUnSupportive(unsupportiveVotes);

        when(game.getVoteResult()).thenReturn(voteResultVo);

        // Act
        voteService.finishVote(roomId);

        // Assert
        verify(game).finishVote();
        verify(game).terminateGame(); // Verify the game should terminate instead of entering negotiation
    }

    // Successful negotiation
    @Test
    void testNegotiate_Success() throws Exception {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        String party = "Current Political Establishment";
        boolean agree = true;

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.getRoom().getRoleHolder().getRole(roleName)).thenReturn(role);
        when(game.isNegotiating()).thenReturn(true);

        Map<String, Boolean> negotiationMap = new HashMap<>();
        when(role.getNegotiation()).thenReturn(negotiationMap);

        // Act
        voteService.negotiate(roomId, roleName, party, agree);

        // Assert
        // Verify the role's negotiation map contains the correct entry
        assertTrue(role.getNegotiation().containsKey(party));
        assertTrue(role.getNegotiation().get(party));
    }

    // Game not found
    @Test
    void testNegotiate_GameNotFound() {
        // Arrange
        String roomId = "invalidRoom";
        String roleName = "role1";
        String party = "Current Political Establishment";
        boolean agree = true;

        when(gameService.getGameContext(roomId)).thenReturn(null);

        // Act & Assert
        assertThrows(GameNotFoundException.class, () -> {
            voteService.negotiate(roomId, roleName, party, agree);
        });
    }

    // Role doesn't exist
    @Test
    void testNegotiate_RoleNotFound() {
        // Arrange
        String roomId = "room1";
        String roleName = "nonExistingRole";
        String party = "Current Political Establishment";
        boolean agree = true;

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.getRoom().getRoleHolder().getRole(roleName)).thenReturn(null);
        when(game.isNegotiating()).thenReturn(true);

        // Act & Assert
        assertThrows(RoleNotFoundException.class, () -> {
            voteService.negotiate(roomId, roleName, party, agree);
        });
    }

    // Not in negotiation phase
    @Test
    void testNegotiate_NotInNegotiatingPhase() {
        // Arrange
        String roomId = "room1";
        String roleName = "role1";
        String party = "Current Political Establishment";
        boolean agree = true;

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.getRoom().getRoleHolder().getRole(roleName)).thenReturn(role);
        when(game.isNegotiating()).thenReturn(false);

        // Act & Assert
        assertThrows(OperationNotAllowedException.class, () -> {
            voteService.negotiate(roomId, roleName, party, agree);
        });
    }

    // continueNegotiation
    @Test
    void testContinueNegotiation_Success() throws Exception {
        // Arrange
        String roomId = "room1";

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.isNegotiating()).thenReturn(true);

        // Create negotiation result object
        NegotiationResultVo negotiationResultVo = new NegotiationResultVo();
        negotiationResultVo.setTarget("Current Political Establishment");

        // Add role's negotiation intentions
        Map<String, Boolean> intends = new HashMap<>();
        intends.put("Russia", true);
        intends.put("Saudi Arabia", true);
        intends.put("New Thule", false);
        // 2 votes support, 1 vote against, negotiation successful
        negotiationResultVo.setIntends(intends);

        when(game.getNegotiationResult()).thenReturn(negotiationResultVo);

        // Act
        voteService.continueNegotiation(roomId);

        // Assert
        verify(game).finishNegotiation();
    }

    // Tie
    @Test
    void testContinueNegotiation_TieVote() throws Exception {
        // Arrange
        String roomId = "room1";

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.isNegotiating()).thenReturn(true);

        // Create negotiation result object
        NegotiationResultVo negotiationResultVo = new NegotiationResultVo();
        negotiationResultVo.setTarget("Current Political Establishment");

        // Add role's negotiation intentions - tie scenario
        Map<String, Boolean> intends = new HashMap<>();
        intends.put("Russia", true);
        intends.put("Saudi Arabia", false);
        // 1 vote support, 1 vote against - tie
        negotiationResultVo.setIntends(intends);

        when(game.getNegotiationResult()).thenReturn(negotiationResultVo);
        when(game.getCurrentNegotiatingTarget()).thenReturn(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT);

        // Act
        voteService.continueNegotiation(roomId);

        // Assert
        // In a tie scenario, according to your code logic, this should be treated as failure
        // Should switch to the next negotiation target
        verify(game).setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT);
    }


    @Test
    void testContinueNegotiation_FailAndPickNext() throws Exception {
        // Arrange
        String roomId = "room1";

        when(gameService.getGameContext(roomId)).thenReturn(game);
        when(game.isNegotiating()).thenReturn(true);

        // Create negotiation result object
        NegotiationResultVo negotiationResultVo = new NegotiationResultVo();
        negotiationResultVo.setTarget("Current Political Establishment");

        // Add role's negotiation intentions
        Map<String, Boolean> intends = new HashMap<>();
        intends.put("Russia", false);
        intends.put("Saudi Arabia", false);
        intends.put("New Thule", true);
        // 1 vote support, 2 votes against, negotiation failed
        negotiationResultVo.setIntends(intends);

        when(game.getNegotiationResult()).thenReturn(negotiationResultVo);
        when(game.getCurrentNegotiatingTarget()).thenReturn(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT);

        // Act
        voteService.continueNegotiation(roomId);

        // Assert
        verify(game).setCurrentNegotiatingTarget(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT);
    }
}