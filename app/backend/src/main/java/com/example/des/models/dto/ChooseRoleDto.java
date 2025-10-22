package com.example.des.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChooseRoleDto {

    private String username;
    private String roleName;
    private Integer slotNumber;

}
