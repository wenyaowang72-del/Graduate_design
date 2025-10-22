package com.example.des.services;

import com.example.des.models.dto.IceCandidateDto;
import com.example.des.models.dto.SdpDto;
import org.springframework.messaging.handler.annotation.Header;

public interface WebRtcService {

    /**
     * 转发 SDP offer 给指定 peer
     * @param roomId 房间 ID
     * @param offer  包含 from/to/sdp
     * @param replyTo 私聊用的 reply-to 目的地，用于给发送者回执
     */
    void sendOffer(String roomId, SdpDto offer, String replyTo);

    /**
     * 转发 SDP answer 给指定 peer
     */
    void sendAnswer(String roomId, SdpDto answer);

    /**
     * 转发 ICE candidate 给指定 peer
     */
    void sendIceCandidate(String roomId, IceCandidateDto ice);
}
