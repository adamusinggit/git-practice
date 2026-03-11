package com.example.demo.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FullUserResponseDTO {

    private Long userid;
    private String name;
    private String department;
    private String title;
    private BigDecimal salary;
    private BigDecimal rrsp;
    private BigDecimal deduction;

    public FullUserResponseDTO(Long userid,
                                String name,
                                String department,
                                String title,
                                BigDecimal salary,
                                BigDecimal rrsp,
                                BigDecimal deduction) {
        this.userid = userid;
        this.name = name;
        this.department = department;
        this.title = title;
        this.salary = salary;
        this.rrsp = rrsp;
        this.deduction = deduction;
    }

    // getters only (no setters needed for read-only DTO)
    public Long getUserid() {
		return userid;
	}

	public String getName() {
		return name;
	}

	public String getDepartment() {
		return department;
	}

	public String getTitle() {
		return title;
	}

	public BigDecimal getSalary() {
		return salary;
	}

	public BigDecimal getRrsp() {
		return rrsp;
	}

	public BigDecimal getDeduction() {
		return deduction;
	}

    
}