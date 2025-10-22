package com.example.des.models.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VoteVo {

    private String roleName;
    private boolean isSupport;
    private Integer voteCount;

}
