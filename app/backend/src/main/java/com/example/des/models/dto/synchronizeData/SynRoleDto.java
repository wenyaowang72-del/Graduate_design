package com.example.des.models.dto.synchronizeData;

import com.example.des.models.dto.SetObjectivesDto;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SynRoleDto {
    String roleName;
    List<SynPlayerDto> members;
    Set<String> objectives;
    int smileyCount;
    int sadCount;
}
