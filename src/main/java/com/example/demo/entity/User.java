package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor   	// required by JPA
// DO NOT use: new User(..), since it will cause problem. use User.builder() instead
@AllArgsConstructor  	// needed for builder. generates full constructor
// instead of code full-args constructor manually — use the builder in the service layer
@Builder              	// generate a builder for easy construction
public class User {

    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userid;

    private String name;
    private Integer age;
    private String sex;
    private String address;
    private String email;
    
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private UserDetail userDetail;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Pay pay;
    
}