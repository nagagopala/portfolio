package com.banking.dto.response;

import lombok.*;

@Data @AllArgsConstructor @Builder
public class AuthResponse {
    private String token;
    private String username;
    private String email;
    private String role;
}
