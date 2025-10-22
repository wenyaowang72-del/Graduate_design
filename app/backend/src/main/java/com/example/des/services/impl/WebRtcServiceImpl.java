package com.example.des.services.impl;

import com.example.des.models.dto.IceCandidateDto;
import com.example.des.models.dto.SdpDto;
import com.example.des.models.dto.response.HttpStatus;
import com.example.des.models.dto.response.ResponseMessage;
import com.example.des.services.WebRtcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebRtcServiceImpl implements WebRtcService {

    private final SimpMessagingTemplate messagingTemplate;
    private static final String ROOM_BASE = "/topic/room/";

    @Override
    public void sendOffer(String roomId, SdpDto offer, String replyTo) {
        // 先给发送者一个 OK 回执
        messagingTemplate.convertAndSend(
                replyTo,
                new ResponseMessage(HttpStatus.OK.getCode(), "webrtc-offer-ack", roomId, "Offer sent")
        );
        // 再把 offer 广播给目标用户
        ResponseMessage msg = new ResponseMessage(
                HttpStatus.OK.getCode(),
                "webrtc-offer",
                offer,
                null
        );
        messagingTemplate.convertAndSend(
                ROOM_BASE + roomId + "/webrtc/offer",
                msg
        );
    }

    @Override
    public void sendAnswer(String roomId, SdpDto answer) {
        ResponseMessage msg = new ResponseMessage(
                HttpStatus.OK.getCode(),
                "webrtc-answer",
                answer,
                null
        );
        messagingTemplate.convertAndSend(
                ROOM_BASE + roomId + "/webrtc/answer",
                msg
        );
    }

    @Override
    public void sendIceCandidate(String roomId, IceCandidateDto ice) {
        ResponseMessage msg = new ResponseMessage(
                HttpStatus.OK.getCode(),
                "webrtc-ice",
                ice,
                null
        );
        messagingTemplate.convertAndSend(
                ROOM_BASE + roomId + "/webrtc/ice",
                msg
        );
    }
}
