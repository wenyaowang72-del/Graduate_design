package com.example.des.models.dto.synchronizeData;

import com.example.des.models.dto.ChatMessageDto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SynDataDto {
    List<SynPlayerDto> players;
    List<SynRoleDto> roles;
    SynRoundStateDto roundState;
    SynVoteDto vote;
    Map<String, List<String>> chatMessages;
}
