package com.example.des.models.dto;

import com.example.des.models.Argument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class updateArgumentDto {
    private String description;

    private boolean valid;
}
