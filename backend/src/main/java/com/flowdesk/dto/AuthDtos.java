package com.flowdesk.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {
    private AuthDtos() { }
    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }
    public record UserView(@JsonSerialize(using=ToStringSerializer.class) Long id,
                           String username, String displayName, String email, String role) { }
    public record LoginResponse(String token, UserView user) { }
}
