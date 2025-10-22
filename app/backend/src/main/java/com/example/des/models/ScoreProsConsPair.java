package com.example.des.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreProsConsPair {
    int score;
    int prosScore;
    int consScore;
}
