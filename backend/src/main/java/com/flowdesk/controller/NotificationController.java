package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.security.LoginPrincipal;
import com.flowdesk.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    @GetMapping
    public ApiResponse<List<OtherDtos.NotificationView>> list(@AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(notificationService.list(actor.getId()));
    }
    @PatchMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id, @AuthenticationPrincipal LoginPrincipal actor) {
        notificationService.markRead(id, actor.getId()); return ApiResponse.ok();
    }
    @PostMapping("/read-all")
    public ApiResponse<Void> markAllRead(@AuthenticationPrincipal LoginPrincipal actor) {
        notificationService.markAllRead(actor.getId()); return ApiResponse.ok();
    }
}
