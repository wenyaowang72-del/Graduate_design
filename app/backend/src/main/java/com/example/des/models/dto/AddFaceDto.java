package com.example.des.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddFaceDto {
    private String roleName;

    @JsonProperty("isSmileFace")
    private boolean isSmileFace;
}
