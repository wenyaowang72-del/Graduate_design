package com.example.des.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

/**
 * Action of every turn every role
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActionDto {
    private String actionDescription;
}
