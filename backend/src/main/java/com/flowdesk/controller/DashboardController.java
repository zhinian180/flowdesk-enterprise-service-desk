package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.security.LoginPrincipal;
import com.flowdesk.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;
    @GetMapping("/summary")
    public ApiResponse<OtherDtos.DashboardView> summary(@AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(dashboardService.summary(actor));
    }
}
