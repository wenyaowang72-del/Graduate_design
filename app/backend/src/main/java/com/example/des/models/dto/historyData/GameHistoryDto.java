package com.example.des.models.dto.historyData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameHistoryDto {
    List<RoundHistoryDto> roundHistory;
}
