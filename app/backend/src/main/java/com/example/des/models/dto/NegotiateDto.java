package com.example.des.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateDto {
    private String roleName;
    private String target;
    private boolean agree;
}
