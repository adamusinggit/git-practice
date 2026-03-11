package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pays")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pay {

    @Id
    private Long userid;

    private BigDecimal salary;
    private BigDecimal rrsp;
    private BigDecimal deduction;
    
    @OneToOne
    @MapsId
    @JoinColumn(name = "userid")
    private User user;
    
}