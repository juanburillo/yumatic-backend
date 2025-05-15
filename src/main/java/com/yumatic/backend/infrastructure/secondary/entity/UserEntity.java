package com.yumatic.backend.infrastructure.secondary.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for each user.

    @Email
    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String name; // Represents the user's first name, not a unique username.

    @Column(nullable = false)
    private String password;

}
