package com.flowdesk.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {
    private AuthDtos() { }
    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }
    public record UserView(Long id, String username, String displayName, String email, String role) { }
    public record LoginResponse(String token, UserView user) { }
}
