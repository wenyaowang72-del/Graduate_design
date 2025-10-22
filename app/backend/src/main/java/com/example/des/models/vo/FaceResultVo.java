package com.example.des.models.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FaceResultVo {
    private String roleName;
    private int smileFace;
    private int sadFace;
}
