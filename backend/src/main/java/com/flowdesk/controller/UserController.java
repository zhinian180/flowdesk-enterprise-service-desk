package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ApiResponse<List<OtherDtos.UserView>> list(@RequestParam(required = false) String role) {
        return ApiResponse.ok(userService.list(role));
    }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OtherDtos.UserView> create(@Valid @RequestBody OtherDtos.CreateUserRequest request) {
        return ApiResponse.ok(userService.create(request));
    }
}
