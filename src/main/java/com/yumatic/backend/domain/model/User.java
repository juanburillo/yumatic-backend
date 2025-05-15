package com.yumatic.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    private Long id; // Unique user's ID.

    private String email; // Unique user's email.

    private String name; // User's first name.

    private String password; // User's password.

}
