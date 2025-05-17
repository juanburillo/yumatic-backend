package com.yumatic.backend.infrastructure.secondary.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for each user.

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String name; // Represents the user's first name, not a unique username.

    @Column(nullable = false)
    private String password;

}
