package com.example.des.models.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NegotiationResultVo {
    String target;
    String nextTarget;
    Map<String, Boolean> intends = new HashMap<>();
}
