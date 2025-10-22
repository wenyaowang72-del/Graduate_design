package com.example.des.models.dto.historyData;

import com.example.des.models.Action;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoundHistoryDto {
    int roundNumber;
    List<TurnHistoryDto> turnHistory;
}
