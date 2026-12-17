package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.AuthDtos;
import com.flowdesk.security.JwtService;
import com.flowdesk.security.LoginPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ApiResponse<AuthDtos.LoginResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        LoginPrincipal principal = (LoginPrincipal) authentication.getPrincipal();
        String token = jwtService.generate(principal);
        return ApiResponse.ok(new AuthDtos.LoginResponse(token, view(principal)));
    }

    @GetMapping("/me")
    public ApiResponse<AuthDtos.UserView> me(@org.springframework.security.core.annotation.AuthenticationPrincipal LoginPrincipal principal) {
        return ApiResponse.ok(view(principal));
    }

    private AuthDtos.UserView view(LoginPrincipal p) {
        return new AuthDtos.UserView(p.getId(), p.getUsername(), p.getDisplayName(), null, p.getRole());
    }
}
