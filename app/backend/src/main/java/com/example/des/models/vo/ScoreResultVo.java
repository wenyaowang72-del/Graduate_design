package com.example.des.models.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreResultVo {
    int pros;
    int cons;
    int totalScore;
    List<Integer> diceList;
    int diceSum;
    boolean succeed;
}
