package com.example.des.models.dto.historyData;

import com.example.des.models.Action;
import com.example.des.models.dto.ArgumentDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurnHistoryDto {
    String roleName;
    Action action;
}
