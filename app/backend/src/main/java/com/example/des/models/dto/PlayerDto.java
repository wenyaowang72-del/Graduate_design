package com.example.des.models.dto;

import com.example.des.models.Role;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerDto {

    String playerId;
    String username;
    @JsonBackReference
    RoleDto role;

}
