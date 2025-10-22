package com.example.des.models.dto;

import com.example.des.models.Player;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDto {

    @NonNull
    private String roleName;
    private String description;
    private int vote;
    private int smileFace;
    private int sadFace;
    @JsonManagedReference
    private List<PlayerDto> players;
    private PlayerDto leader;

}
