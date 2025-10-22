package com.example.des;

import com.example.des.controller.RoleController;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.dto.AddFaceDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.vo.FaceResultVo;
import com.example.des.services.GameService;
import com.example.des.services.RoleService;
import com.example.des.util.StompMessageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AddFaceTest {

    @Mock
    private GameService gameService;

    @Mock
    private RoleService roleService;

    @Mock
    private StompMessageUtil stompMessageUtil;

    @InjectMocks
    private RoleController roleController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAddFace_GameInVotingPhase() throws Exception {
        // Test when the game is in voting phase
        String roomId = "room1";
        String replyTo = "replyTo";
        AddFaceDto addFaceDto = new AddFaceDto("New Thule", true);

        // Mock game exists and is in voting phase
        when(gameService.isValidGame(roomId)).thenReturn(true);
        when(gameService.isVoting(roomId)).thenReturn(true);

        roleController.addFace(addFaceDto, roomId, replyTo);

        // Verify error message returned
        verify(stompMessageUtil, times(1)).replyErr(
                eq(replyTo),
                eq(HttpStatus.BAD_REQUEST),
                eq("addFace"),
                eq("Game is already in voting phase")
        );
        // Verify roleService was not called
        verify(roleService, never()).addSmileFace(anyString(), anyString());
        verify(roleService, never()).addSadFace(anyString(), anyString());
    }

    @Test
    public void testAddFace_GameVoteFinished() throws Exception {
        // Test when voting has already finished
        String roomId = "room1";
        String replyTo = "replyTo";
        AddFaceDto addFaceDto = new AddFaceDto("New Thule", true);

        // Mock game exists, not in voting phase, but voting has finished
        when(gameService.isValidGame(roomId)).thenReturn(true);
        when(gameService.isVoting(roomId)).thenReturn(false);
        when(gameService.voteFinished(roomId)).thenReturn(true);

        roleController.addFace(addFaceDto, roomId, replyTo);

        // Verify error message returned
        verify(stompMessageUtil, times(1)).replyErr(
                eq(replyTo),
                eq(HttpStatus.BAD_REQUEST),
                eq("addFace"),
                eq("Game is already in voting phase")
        );
        // Verify roleService was not called
        verify(roleService, never()).addSmileFace(anyString(), anyString());
        verify(roleService, never()).addSadFace(anyString(), anyString());
    }

    @Test
    public void testAddFace_AddSadFace_Success() throws Exception {
        // Test successful addition of a sad face
        String roomId = "room1";
        String replyTo = "replyTo";
        AddFaceDto addFaceDto = new AddFaceDto("New Thule", false); // false indicates sad face
        FaceResultVo expectedFaceResultVo = new FaceResultVo("New Thule", 0, 1);

        // Mock game exists and is not in voting phase
        when(gameService.isValidGame(roomId)).thenReturn(true);
        when(gameService.isVoting(roomId)).thenReturn(false);
        when(gameService.voteFinished(roomId)).thenReturn(false);
        // Mock successful sad face addition
        when(roleService.addSadFace(roomId, "New Thule")).thenReturn(expectedFaceResultVo);

        roleController.addFace(addFaceDto, roomId, replyTo);

        // Verify addSadFace method was called
        verify(roleService, times(1)).addSadFace(roomId, "New Thule");
        // Verify addSmileFace method was not called
        verify(roleService, never()).addSmileFace(anyString(), anyString());
        // Verify broadcasting and replying
        verify(stompMessageUtil, times(1)).broadcastToRoom(eq(roomId), eq("addFace"), eq(expectedFaceResultVo));
        verify(stompMessageUtil, times(1)).replySuc(eq(replyTo), eq("addFace"), eq(expectedFaceResultVo.toString()));
    }

    @Test
    public void testAddFace_RoleNotFound() throws Exception {
        // Test when role does not exist
        String roomId = "room1";
        String replyTo = "replyTo";
        String nonExistentRole = "NonExistentRole";
        AddFaceDto addFaceDto = new AddFaceDto(nonExistentRole, true);

        // Mock game exists and is not in voting phase
        when(gameService.isValidGame(roomId)).thenReturn(true);
        when(gameService.isVoting(roomId)).thenReturn(false);
        when(gameService.voteFinished(roomId)).thenReturn(false);
        // Mock role not found
        when(roleService.addSmileFace(roomId, nonExistentRole)).thenThrow(
                new RoleNotFoundException("Role not found: " + nonExistentRole)
        );

        roleController.addFace(addFaceDto, roomId, replyTo);

        // Verify error handling
        verify(stompMessageUtil, times(1)).replyErr(
                eq(replyTo),
                eq(HttpStatus.BAD_REQUEST),
                eq("addFace"),
                eq("Role not found: " + nonExistentRole)
        );
    }

    @Test
    public void testAddFace_NullRoleName() throws Exception {
        // Test when role name is null
        String roomId = "room1";
        String replyTo = "replyTo";
        AddFaceDto addFaceDto = new AddFaceDto(null, true);

        // Mock game exists and is not in voting phase
        when(gameService.isValidGame(roomId)).thenReturn(true);
        when(gameService.isVoting(roomId)).thenReturn(false);
        when(gameService.voteFinished(roomId)).thenReturn(false);
        // Mock exception for null role name
        when(roleService.addSmileFace(roomId, null)).thenThrow(
                new IllegalArgumentException("Role name cannot be null or empty")
        );

        roleController.addFace(addFaceDto, roomId, replyTo);

        // Verify error handling - should be treated as internal server error
        verify(stompMessageUtil, times(1)).replyErr(
                eq(replyTo),
                eq(HttpStatus.INTERNAL_SERVER_ERROR),
                eq("addFace"),
                eq("Unexpected error occurred.")
        );
    }

    @Test
    public void testGetFaces_RoleNotFound() throws Exception {
        // Test getting faces when role does not exist
        String roomId = "room1";
        String nonExistentRole = "NonExistentRole";

        // Mock game exists
        when(gameService.isValidGame(roomId)).thenReturn(true);
        // Mock role not found
        when(roleService.getFaces(roomId, nonExistentRole)).thenThrow(
                new RoleNotFoundException("Role not found: " + nonExistentRole)
        );

        ResponseEntity<FaceResultVo> response = roleController.getFaces(roomId, nonExistentRole);

        // Verify status 400 (Bad Request) is returned
        assertEquals(400, response.getStatusCodeValue());
    }
}
