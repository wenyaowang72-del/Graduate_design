package com.example.des;

import com.example.des.controller.RoomController;
import com.example.des.services.impl.GameServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.verify;

public class CreateRoomTest {

    @Mock
    private GameServiceImpl gameService;

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @InjectMocks
    private RoomController roomController;

    private static final String FACILITATOR_REPLIES_HEADER = "topic/replies/facilitator";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

//    @Test
//    public void testCreateRoomSuccessfully() throws Exception {
//        GameSettingDto gameSettingDto = new GameSettingDto(100, 100, 100, 4);
//
//        roomController.createRoom(gameSettingDto, FACILITATOR_REPLIES_HEADER);
//
//        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);
//        ArgumentCaptor<ResponseMessage> messageCaptor = ArgumentCaptor.forClass(ResponseMessage.class);
//
//        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
//        assertEquals(FACILITATOR_REPLIES_HEADER, destinationCaptor.getValue());
//
//        ResponseMessage response = messageCaptor.getValue();
//        assertAll("Response of creating room",
//                () -> assertNotNull(response),
//                () -> assertEquals(HttpStatus.CREATED.getCode(), response.getStatus()),
//                () -> assertEquals("create", response.getType()));
//    }
//
//    @Test
//    public void testCreateRoomWithInvalidData() throws Exception {
//        GameSettingDto invalidSetup = new GameSettingDto();
//
//        assertThrows(RuntimeException.class, () -> roomController.createRoom(invalidSetup, FACILITATOR_REPLIES_HEADER));
//
//        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);
//        ArgumentCaptor<ResponseMessage> messageCaptor = ArgumentCaptor.forClass(ResponseMessage.class);
//
//        verify(simpMessagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());
//        assertEquals(FACILITATOR_REPLIES_HEADER, destinationCaptor.getValue());
//
//        ResponseMessage response = messageCaptor.getValue();
//        assertAll("Response of creating room with invalid data",
//                () -> assertNotNull(response),
//                () -> assertEquals(HttpStatus.BAD_REQUEST.getCode(), response.getStatus()));
//    }
}
