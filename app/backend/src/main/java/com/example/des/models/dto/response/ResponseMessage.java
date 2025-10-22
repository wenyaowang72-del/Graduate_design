package com.example.des.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.w3c.dom.Text;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseMessage {

    private Integer status;
    private String type;
    private Object body;
    private String message;

}
