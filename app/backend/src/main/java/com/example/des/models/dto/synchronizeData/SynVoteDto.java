package com.example.des.models.dto.synchronizeData;

import com.example.des.models.vo.VoteResultVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SynVoteDto {
    String selectedParty;
    boolean submitted;
    VoteResultVo result;
}
