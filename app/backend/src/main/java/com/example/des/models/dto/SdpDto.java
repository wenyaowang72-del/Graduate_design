package com.example.des.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SdpDto {
    private String from;   // 发起者用户名
    private String to;     // 接收者用户名
    private String sdp;    // SDP offer/answer
}