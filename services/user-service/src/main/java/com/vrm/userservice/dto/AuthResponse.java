package com.vrm.userservice.dto;

import com.vrm.userservice.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType;
    private long expiresIn;
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
}
