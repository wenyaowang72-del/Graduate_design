package com.example.des.models.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoteResultVo {
    Map<String, Integer> supportive = new HashMap<>();
    Map<String, Integer> unSupportive = new HashMap<>();
    boolean needNegotiation;
    String firstNegotiateTarget;
}
