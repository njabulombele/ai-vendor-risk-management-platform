package com.vrm.userservice.dto;

import com.vrm.userservice.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
    private boolean active;
    private String department;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
}
