package com.example.des;

import com.example.des.controller.RoomController;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.models.*;
import com.example.des.models.dto.SetObjectivesDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.services.RoomService;
import com.example.des.services.impl.GameServiceImpl;
import com.example.des.util.RoleHolder;
import com.example.des.util.StaticData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ChooseObjectivesTest {

    @Mock
    private GameServiceImpl gameService;

    @Mock
    private RoomService roomService;

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @InjectMocks
    private RoomController roomController;

    private final String ROOM_ID = "room123";
    private final String INVALID_ROOM_ID = "room404";
    private final String PLAYER_NAME = "John";
    private final String ROLE_NAME = "Russia";
    private final String INVALID_ROLE_NAME = "InvalidRole";
    private final String PLAYER_REPLY_ENDPOINT = "/topic/replies";
    private final String OBJECTIVE_CONTENT = "Goal1";
    private final String NON_EXISTING_OBJECTIVE = "NonExistingGoal";

    private ArgumentCaptor<String> destinationCaptor;
    private ArgumentCaptor<ResponseMessage> messageCaptor;

    private Room room;
    private Role role;
    private Game game;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // Setup room
        room = new Room();
        room.setId(ROOM_ID);

        // Setup player
        Player player = new Player(PLAYER_NAME);
        room.addPlayer(player);

        // Setup role
        role = new Role();
        role.setRoleName(ROLE_NAME);
        role.setObjectives(new HashSet<>());

        // Add role to room
        RoleHolder roleHolder = new RoleHolder();
        roleHolder.addRole(role);
        room.getRoleHolder().addRole(role);

        // Assign role to player
        room.chooseRole(player, role);

        // Setup game
        game = new Game(room, new Game.GameSettings(100, 100, 100, 4));

        // Setup mocks
        when(gameService.getGameContext(ROOM_ID)).thenReturn(game);
        when(roomService.roomExists(ROOM_ID)).thenReturn(true);
        when(roomService.roomExists(INVALID_ROOM_ID)).thenReturn(false);
        when(roomService.roleExists(ROOM_ID, ROLE_NAME)).thenReturn(true);
        when(roomService.roleExists(ROOM_ID, INVALID_ROLE_NAME)).thenReturn(false);

        // Setup argument captors
        destinationCaptor = ArgumentCaptor.forClass(String.class);
        messageCaptor = ArgumentCaptor.forClass(ResponseMessage.class);
    }

    // 1. Test adding an objective successfully
    @Test
    public void testAddObjective() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenReturn(true);

        // Act
        roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        // Verify private reply
        assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0));
        assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus());
        assertEquals("objective", capturedMessages.get(0).getType());

        // Verify broadcast to room
        assertEquals(StaticData.getRoomTopicChanel(ROOM_ID), capturedDestinations.get(1));
        assertEquals("add objective", capturedMessages.get(1).getType());
    }

    // 2. Test removing an objective successfully
    @Test
    public void testRemoveObjective() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("removed")))
                .thenReturn(true);

        // Act
        roomController.handleRemoveObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        // Verify private reply
        assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0));
        assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus());
        assertEquals("objective", capturedMessages.get(0).getType());

        // Verify broadcast to room
        assertEquals(StaticData.getRoomTopicChanel(ROOM_ID), capturedDestinations.get(1));
        assertEquals("remove objective", capturedMessages.get(1).getType());
    }

    // 3. Test adding an objective with invalid room ID
    @Test
    public void testAddObjectiveWithInvalidRoomId() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        // Act
        roomController.handleAddObjective(objectivesDto, INVALID_ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());
        ResponseMessage response = messageCaptor.getValue();
        assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus());
        assertEquals("objective", response.getType());
    }

    // 4. Test removing an objective with invalid room ID
    @Test
    public void testRemoveObjectiveWithInvalidRoomId() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        // Act
        roomController.handleRemoveObjective(objectivesDto, INVALID_ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());
        ResponseMessage response = messageCaptor.getValue();
        assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus());
        assertEquals("objective", response.getType());
    }

    // 5. Test adding an objective with invalid role name
    @Test
    public void testAddObjectiveWithInvalidRoleName() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(INVALID_ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        // Act
        roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());
        ResponseMessage response = messageCaptor.getValue();
        assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus());
        assertEquals("objective", response.getType());
    }

    // 6. Test removing an objective with invalid role name
    @Test
    public void testRemoveObjectiveWithInvalidRoleName() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(INVALID_ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        // Act
        roomController.handleRemoveObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(PLAYER_REPLY_ENDPOINT, destinationCaptor.getValue());
        ResponseMessage response = messageCaptor.getValue();
        assertEquals(HttpStatus.NOT_FOUND.getCode(), response.getStatus());
        assertEquals("objective", response.getType());
    }

    // 7. Test removing a non-existing objective
    @Test
    public void testRemoveNonExistingObjective() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(NON_EXISTING_OBJECTIVE);

        // Use doAnswer() instead of doThrow()
        doAnswer(invocation -> {
            throw new OperationNotAllowedException("Objective does not exist");
        }).when(roomService).updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("removed"));

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            roomController.handleRemoveObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
        assertEquals("Objective does not exist", exception.getMessage());
    }

    // 8. Test adding an objective with empty content
    @Test
    public void testAddEmptyObjective() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective("");

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenThrow(new IllegalArgumentException("Objective content cannot be empty"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
    }

    // 9. Test adding an overly long objective content (assuming max length limit)
    @Test
    public void testAddTooLongObjective() throws Exception {
        // Arrange
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1001; i++) { // assume max length is 1000
            sb.append("a");
        }
        String tooLongObjective = sb.toString();

        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(tooLongObjective);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenThrow(new IllegalArgumentException("Objective content too long"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
    }

    // 10. Test adding an objective when the list is full (assuming max number limit)
    @Test
    public void testAddObjectiveWhenListIsFull() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective("NewObjective");

        // Use doAnswer() instead of doThrow()
        doAnswer(invocation -> {
            throw new OperationNotAllowedException("Maximum number of objectives reached");
        }).when(roomService).updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added"));

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
        assertEquals("Maximum number of objectives reached", exception.getMessage());
    }

    // 11. Test service exception
    @Test
    public void testServiceException() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
    }

    // 12. Test adding a duplicate objective
    @Test
    public void testAddDuplicateObjective() throws Exception {
        // Arrange
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(OBJECTIVE_CONTENT);

        // Use doAnswer() instead of doThrow()
        doAnswer(invocation -> {
            throw new OperationNotAllowedException("Objective already exists");
        }).when(roomService).updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added"));

        // Act & Assert
        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class, () -> {
            roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);
        });
        assertEquals("Objective already exists", exception.getMessage());
    }

    // Test adding an objective with exactly maximum length content (valid boundary case)
    @Test
    public void testAddMaxLengthObjective() throws Exception {
        // Arrange
        int MAX_LENGTH = 1000; // assume max length is 1000
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MAX_LENGTH; i++) {
            sb.append("a");
        }
        String maxLengthObjective = sb.toString();

        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective(maxLengthObjective);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenReturn(true);

        // Act
        roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        // Verify private reply
        assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0));
        assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus());
        assertEquals("objective", capturedMessages.get(0).getType());
    }

    // Test adding an objective when the list is almost full (valid boundary case)
    @Test
    public void testAddObjectiveWhenListIsAlmostFull() throws Exception {
        // Arrange - assume maximum allowed objectives is 5, currently 4 exist
        SetObjectivesDto objectivesDto = new SetObjectivesDto();
        objectivesDto.setRoleName(ROLE_NAME);
        objectivesDto.setObjective("LastValidObjective");

        // Simulate existing 4 objectives
        Set<String> existingObjectives = new HashSet<>();
        existingObjectives.add("Objective1");
        existingObjectives.add("Objective2");
        existingObjectives.add("Objective3");
        existingObjectives.add("Objective4");
        role.setObjectives(existingObjectives);

        when(roomService.updateObjectives(eq(objectivesDto), eq(ROOM_ID), any(), eq("added")))
                .thenReturn(true);

        // Act
        roomController.handleAddObjective(objectivesDto, ROOM_ID, PLAYER_REPLY_ENDPOINT);

        // Assert
        verify(simpMessagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        List<String> capturedDestinations = destinationCaptor.getAllValues();
        List<ResponseMessage> capturedMessages = messageCaptor.getAllValues();

        // Verify private reply
        assertEquals(PLAYER_REPLY_ENDPOINT, capturedDestinations.get(0));
        assertEquals(HttpStatus.OK.getCode(), capturedMessages.get(0).getStatus());
        assertEquals("objective", capturedMessages.get(0).getType());

        // Verify broadcast to room
        assertEquals(StaticData.getRoomTopicChanel(ROOM_ID), capturedDestinations.get(1));
        assertEquals("add objective", capturedMessages.get(1).getType());
    }
}