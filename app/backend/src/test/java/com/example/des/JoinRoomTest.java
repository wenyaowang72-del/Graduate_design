package com.example.des;

import com.example.des.controller.RoomController;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.UserNotFoundException;
import com.example.des.models.Game;
import com.example.des.models.Player;
import com.example.des.models.Role;
import com.example.des.models.Room;
import com.example.des.models.dto.ChooseRoleDto;
import com.example.des.models.dto.GameSettingDto;
import com.example.des.models.dto.JoinPlayerDto;
import com.example.des.models.dto.SetObjectivesDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.models.dto.synchronizeData.SynDataDto;
import com.example.des.services.GameService;
import com.example.des.services.RoomService;
import com.example.des.services.impl.GameServiceImpl;
import com.example.des.util.StaticData;
import com.example.des.util.StompMessageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class JoinRoomTest {

    @Mock
    private GameServiceImpl gameService;

    @Mock
    private RoomService roomService;

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @Mock
    private StompMessageUtil stompMessageUtil;

    @InjectMocks
    private RoomController roomController;

    private MockMvc mockMvc;

    private static final String ROOM_ID = "room123";
    private static final String SUBSCRIBE_ENDPOINT = "/topic/room/";
    private static final String PLAYER_REPLY_ENDPOINT = "/topic/replies";
    private static final int NUMBER_OF_THREADS = 5;
    private static final String EXISTING_PLAYER_NAME = "Ash";
    private static final int MAX_PLAYERS = 6; // Assuming the room can accommodate a maximum of 6 players

    private Room room;
    private Game game;

    private ArgumentCaptor<String> destinationCaptor;
    private ArgumentCaptor<ResponseMessage> messageCaptor;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(roomController).build();

        room = new Room();
        room.setId(ROOM_ID);
        // Add a pre-set player
        room.addPlayer(new Player(EXISTING_PLAYER_NAME));

        game = new Game(room, new Game.GameSettings(100, 100, 100, 4));

        // Set up RoomService behavior
        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomExists(anyString())).thenReturn(false);
        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);

        // Set up GameService behavior
        when(gameService.getGameContext(ROOM_ID)).thenReturn(game);
        when(gameService.isValidGame(ROOM_ID)).thenReturn(true);

        destinationCaptor = ArgumentCaptor.forClass(String.class);
        messageCaptor = ArgumentCaptor.forClass(ResponseMessage.class);
    }

    @Test
    public void testJoinRoomSuccessfully() throws Exception {
        // Setup
        String playerName = "John";
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(playerName);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);
        when(roomService.playerExists(ROOM_ID, playerName)).thenReturn(false);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate, times(3)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        assertEquals(3, capturedDestinations.size());

        // Check the success message sent to the sender
        assertAll("Response of joining a room",
                () -> assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0)),
                () -> assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus()),
                () -> assertEquals("join", capturedMessages.get(0).getType())
        );

        assertAll("Response of total number of rounds",
                () -> assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(1)),
                () -> assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(1).getStatus()),
                () -> assertEquals("total round", capturedMessages.get(1).getType())
        );

        // Check the message broadcast to others in the room
        assertAll("Broadcasting the message to players within the room that a new player has join the room",
                () -> assertEquals(SUBSCRIBE_ENDPOINT+ROOM_ID, capturedDestinations.get(2)),
                () -> assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(2).getStatus()),
                () -> assertEquals("join", capturedMessages.get(2).getType())
        );

        // Verify that the player was added to the room
        verify(roomService).addPlayerInRoom(eq(ROOM_ID), any(Player.class));
    }

    @Test
    public void testJoinRoomWithWrongRoomId() throws Exception {
        // Setup
        String playerName = "John";
        String nonExistingRoomId = "room404";
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(playerName);

        when(roomService.roomExists(nonExistingRoomId)).thenReturn(false);

        // Execute
        roomController.handleJoin(joinPlayerDto, nonExistingRoomId, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to sender the room does not exist",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus()),
                () -> assertEquals("join", response.getType())
        );
    }

    @Test
    public void testJoinRoomWithExistingPlayerName() throws Exception {
        // Setup
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(EXISTING_PLAYER_NAME);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user the player name has existed",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()),
                () -> assertEquals("join", response.getType())
        );
    }

    @Test
    public void testJoinRoomWithFullRoom() throws Exception {
        // Setup
        String playerName = "John";
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(playerName);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(true);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user the room is full",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE.getCode(), response.getStatus()),
                () -> assertEquals("join", response.getType())
        );
    }

    @Test
    public void testJoinRoomWithFacilitatorName() throws Exception {
        // Setup
        String facilitatorName = "Facilitator";
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(facilitatorName);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify stompMessageUtil.replyErr is called
        verify(stompMessageUtil).replyErr(
                eq(PLAYER_REPLY_ENDPOINT),
                eq(HttpStatus.BAD_REQUEST),
                eq("join"),
                contains("Your name cannot be 'Facilitator'")
        );

        // Verify no player was added to the room
        verify(roomService, never()).addPlayerInRoom(anyString(), any(Player.class));
    }

    @Test
    public void testChooseRoleSuccessfully() throws Exception {
        // Setup
        String roleName = "Hofstad Network";
        int slotNumber = 1;
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto(EXISTING_PLAYER_NAME, roleName, slotNumber);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, roleName)).thenReturn(true);
        when(roomService.assignRoleToPlayer(ROOM_ID, EXISTING_PLAYER_NAME, roleName, slotNumber))
                .thenReturn("Role assigned successfully");

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        assertEquals(2, capturedDestinations.size());

        // Check the message sent to the sender
        assertAll("Respond to sender that successfully choose the role",
                () -> assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0)),
                () -> assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus()),
                () -> assertEquals("choose role", capturedMessages.get(0).getType())
        );

        // Check the message broadcast to other players
        assertAll("Broadcasting to other players the choosing role message",
                () -> assertEquals(SUBSCRIBE_ENDPOINT+ROOM_ID, capturedDestinations.get(1)),
                () -> assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(1).getStatus()),
                () -> assertEquals("choose role", capturedMessages.get(1).getType())
        );
    }

    @Test
    public void testChooseRoleWithWrongRoomId() throws Exception {
        // Setup
        String roleName = "Hofstad Network";
        String nonExistingRoomId = "room404";
        int slotNumber = 1;
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto(EXISTING_PLAYER_NAME, roleName, slotNumber);

        when(roomService.roomExists(nonExistingRoomId)).thenReturn(false);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, nonExistingRoomId, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to sender the room does not exist",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus()),
                () -> assertEquals("choose role", response.getType())
        );
    }

    @Test
    public void testChooseRoleWithoutPlayerName() throws Exception {
        // Setup
        String roleName = "Hofstad Network";
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto();
        chooseRoleDto.setRoleName(roleName);
        chooseRoleDto.setSlotNumber(1);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user that is bad request",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()),
                () -> assertEquals("choose role", response.getType())
        );
    }

    @Test
    public void testChooseRoleWithoutRoleName() throws Exception {
        // Setup
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto();
        chooseRoleDto.setUsername(EXISTING_PLAYER_NAME);
        chooseRoleDto.setSlotNumber(1);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, null)).thenReturn(false);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user that is bad request",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()),
                () -> assertEquals("choose role", response.getType())
        );
    }

    @Test
    public void testJoinRoomWithNullUsername() throws Exception {
        // Setup
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto(null);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify stompMessageUtil.replyErr is called to reject null username
        verify(stompMessageUtil).replyErr(
                eq(PLAYER_REPLY_ENDPOINT),
                eq(HttpStatus.BAD_REQUEST),
                eq("join"),
                contains("Username cannot be null or empty")
        );

        // Verify no player was added to the room
        verify(roomService, never()).addPlayerInRoom(anyString(), any(Player.class));
    }

    @Test
    public void testJoinRoomWithEmptyUsername() throws Exception {
        // Setup
        JoinPlayerDto joinPlayerDto = new JoinPlayerDto("");

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);

        // Execute
        roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify stompMessageUtil.replyErr is called to reject empty username
        verify(stompMessageUtil).replyErr(
                eq(PLAYER_REPLY_ENDPOINT),
                eq(HttpStatus.BAD_REQUEST),
                eq("join"),
                contains("Username cannot be null or empty")
        );

        // Verify no player was added to the room
        verify(roomService, never()).addPlayerInRoom(anyString(), any(Player.class));
    }

    @Test
    public void testChooseRoleWithEmptyUsername() throws Exception {
        // Setup
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto("", "Hofstad Network", 1);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, "")).thenReturn(false);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(eq(PLAYER_REPLY_ENDPOINT), any(ResponseMessage.class));
    }

    @Test
    public void testChooseRoleWithEmptyRoleName() throws Exception {
        // Setup
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto(EXISTING_PLAYER_NAME, "", 1);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, "")).thenReturn(false);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(eq(PLAYER_REPLY_ENDPOINT), any(ResponseMessage.class));
    }

    @Test
    public void testChooseRoleWithInvalidSlot() throws Exception {
        // Setup
        String roleName = "Hofstad Network";
        int occupiedSlot = 1;
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto(EXISTING_PLAYER_NAME, roleName, occupiedSlot);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, roleName)).thenReturn(true);
        when(roomService.assignRoleToPlayer(ROOM_ID, EXISTING_PLAYER_NAME, roleName, occupiedSlot))
                .thenThrow(new OperationNotAllowedException("Slot is already occupied"));

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user that slot is already occupied",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()),
                () -> assertEquals("choose role", response.getType())
        );
    }

    @Test
    public void testChooseRoleWithNonExistentRole() throws Exception {
        // Setup
        String nonExistentRole = "Non-existent Role";
        int slotNumber = 1;
        ChooseRoleDto chooseRoleDto = new ChooseRoleDto(EXISTING_PLAYER_NAME, nonExistentRole, slotNumber);

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.playerExists(ROOM_ID, EXISTING_PLAYER_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, nonExistentRole)).thenReturn(false);

        // Execute
        roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Verify
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());

        ResponseMessage response = messageCaptor.getValue();
        assertAll("Respond to user that role does not exist",
                () -> assertNotNull(response),
                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()),
                () -> assertEquals("choose role", response.getType())
        );
    }

    @Test
    public void testConcurrentJoinRoom() throws Exception {
        // Setup
        ExecutorService executor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
        List<Callable<Void>> tasks = new ArrayList<>();

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomIsFull(ROOM_ID)).thenReturn(false);
        // Ensure all player names are new (don't exist)
        for (int i = 0; i < NUMBER_OF_THREADS; i++) {
            String playerName = "Player" + i;
            when(roomService.playerExists(ROOM_ID, playerName)).thenReturn(false);
        }

        // Create multiple concurrent join tasks
        for (int i = 0; i < NUMBER_OF_THREADS; i++) {
            int finalI = i;
            tasks.add(() -> {
                JoinPlayerDto joinPlayerDto = new JoinPlayerDto("Player" + finalI);
                roomController.handleJoin(joinPlayerDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
                return null;
            });
        }

        // Execute concurrent tasks
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> future : futures) {
            future.get();
        }
        executor.shutdown();

        // Verify that each player was added to the room
        verify(roomService, times(NUMBER_OF_THREADS)).addPlayerInRoom(eq(ROOM_ID), any(Player.class));

        // Verify message sending
        verify(simpMessagingTemplate, times(NUMBER_OF_THREADS * 3)).convertAndSend(any(String.class), any(ResponseMessage.class));
    }

    @Test
    public void testConcurrentChooseRole() throws Exception {
        // Setup
        ExecutorService executor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
        List<Callable<Void>> tasks = new ArrayList<>();
        List<String> roleList = List.of(
                "Hofstad Network",
                "Saudi Arabia",
                "New Thule",
                "The Dutch Coalition Government",
                "The Dutch Emergency Services"
        );

        when(roomService.roomExists(ROOM_ID)).thenReturn(true);

        // Prepare a player and role for each thread
        for (int i = 0; i < NUMBER_OF_THREADS; i++) {
            String playerName = "Player" + i;
            String roleName = roleList.get(i);

            // Mock player exists
            when(roomService.playerExists(ROOM_ID, playerName)).thenReturn(true);
            // Mock role exists
            when(roomService.roleExists(ROOM_ID, roleName)).thenReturn(true);
            // Mock role assignment success
            when(roomService.assignRoleToPlayer(eq(ROOM_ID), eq(playerName), eq(roleName), anyInt()))
                    .thenReturn("Role assigned successfully");
        }

        // Create multiple concurrent role selection tasks
        for (int i = 0; i < NUMBER_OF_THREADS; i++) {
            int finalI = i;
            String playerName = "Player" + finalI;
            String roleName = roleList.get(finalI);

            tasks.add(() -> {
                ChooseRoleDto chooseRoleDto = new ChooseRoleDto(playerName, roleName, finalI + 1);
                roomController.handleChooseRole(chooseRoleDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
                return null;
            });
        }

        // Execute concurrent tasks
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> future : futures) {
            future.get();
        }
        executor.shutdown();

        // Verify role assignment attempts
        verify(roomService, times(NUMBER_OF_THREADS)).assignRoleToPlayer(
                eq(ROOM_ID), anyString(), anyString(), anyInt());

        // Verify message sending (each successful role selection should send two messages)
        verify(simpMessagingTemplate, times(NUMBER_OF_THREADS * 2)).convertAndSend(any(String.class), any(ResponseMessage.class));
    }
}