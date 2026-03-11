package com.example.demo.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO Classes (for REST responses)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FullUserDTO {
    private Long userid;
    private String name;
    private Integer age;
    private String sex;
    private String address;
    private String email;

    private String department;
    private String title;
    private String superviser;

    private BigDecimal salary;
    private BigDecimal rrsp;
    private BigDecimal deduction;
}
