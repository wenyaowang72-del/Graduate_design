package com.example.des.models.dto;

import com.example.des.models.Player;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JoinPlayerDto {

    String username;

    public Player toPlayer() {
        return new Player(username);
    }

}
