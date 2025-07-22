package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteUserRequest {

    @NotBlank(message = "Password must be specified")
    @Size(max = 128, message = "Password must not exceed 128 characters")
    private String password;

}
