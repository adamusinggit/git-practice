package com.example.demo.dto;

import lombok.Data;

@Data
public class UserRequestDTO {
    private Long userid;
    private String name;
    private Integer age;
    private String sex;
    private String address;
    private String email;
}