package com.example.des.controller;

import com.example.des.models.dto.IceCandidateDto;
import com.example.des.models.dto.SdpDto;
import com.example.des.services.WebRtcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@Slf4j
@RequiredArgsConstructor
@MessageMapping("/webrtc")
public class WebRtcController {

    private final WebRtcService webRtcService;

    /**
     * 处理 SDP offer
     */
    @MessageMapping("/offer/{roomId}")
    public void handleOffer(
            @Payload SdpDto offerDto,
            @DestinationVariable String roomId,
            @Header("reply-to") String replyTo) {

        log.info("WebRTC Offer in room {}: from {} → {}", roomId, offerDto.getFrom(), offerDto.getTo());
        webRtcService.sendOffer(roomId, offerDto, replyTo);
    }

    /**
     * 处理 SDP answer
     */
    @MessageMapping("/answer/{roomId}")
    public void handleAnswer(
            @Payload SdpDto answerDto,
            @DestinationVariable String roomId) {

        log.info("WebRTC Answer in room {}: from {} → {}", roomId, answerDto.getFrom(), answerDto.getTo());
        webRtcService.sendAnswer(roomId, answerDto);
    }

    /**
     * 处理 ICE candidate
     */
    @MessageMapping("/ice/{roomId}")
    public void handleIce(
            @Payload IceCandidateDto iceDto,
            @DestinationVariable String roomId) {

        log.info("WebRTC ICE in room {}: from {} → {}", roomId, iceDto.getFrom(), iceDto.getTo());
        webRtcService.sendIceCandidate(roomId, iceDto);
    }
}
