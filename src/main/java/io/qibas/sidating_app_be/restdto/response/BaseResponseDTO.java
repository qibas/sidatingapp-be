package io.qibas.sidating_app_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponseDTO <T>{
    private int status;
    private String message;
    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    private Date timestamp;
    private T data;
}