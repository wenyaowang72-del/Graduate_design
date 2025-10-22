package com.example.des.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The evaluation unit for each character's actions in each round
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArgumentDto {
    // TODO: To be defined

    private boolean isValid;

    private String description;

    private boolean isSupport;

    private String senderRole;

    private String senderUser;
}
