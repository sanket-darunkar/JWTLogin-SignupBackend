package com.basicauth.jwtauth.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="Admin")
@Data
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true,nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String role = "ADMIN";

}
