package com.desofs.project.user.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private UUID id;
    @Size(max = 50)
    private String username;
    @Email
    @Size(max = 100)
    private String email;
    @Size(max = 20)
    private String role;
    private LocalDateTime createdAt;
}
