package com.example.CRUD.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FollowStatusResponseDto {
    private String status;
    private String message;
}
