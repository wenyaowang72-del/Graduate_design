package com.example.des.models.dto.synchronizeData;

import com.example.des.models.Action;
import com.example.des.models.dto.ActionDto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SynRoundStateDto {
    int currentRound;
    int currentTurn;
    List<Action> actionDtos;

}
