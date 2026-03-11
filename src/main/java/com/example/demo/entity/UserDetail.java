package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_details", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetail {

    @Id
    private Long userid;

    private String department;
    private String title;
    private String superviser;
    
    @OneToOne
    @MapsId
    @JoinColumn(name = "userid")
    private User user;
    
}