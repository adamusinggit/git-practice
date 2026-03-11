package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponseDTO {
    private Long userid;
    private String name;
    private Integer age;
    private String email;
}
