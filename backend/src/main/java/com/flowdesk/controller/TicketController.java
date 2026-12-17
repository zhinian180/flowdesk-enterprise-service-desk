package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.TicketDtos;
import com.flowdesk.security.LoginPrincipal;
import com.flowdesk.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @GetMapping
    public ApiResponse<TicketDtos.PageResponse<TicketDtos.TicketView>> list(
            @RequestParam(required = false) String status, @RequestParam(required = false) String priority,
            @RequestParam(required = false) String keyword, @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size, @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.list(status, priority, keyword, page, size, actor));
    }
    @PostMapping
    public ApiResponse<TicketDtos.TicketView> create(@Valid @RequestBody TicketDtos.CreateRequest request,
                                                       @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.create(request, actor));
    }
    @GetMapping("/{id}")
    public ApiResponse<TicketDtos.DetailResponse> detail(@PathVariable Long id, @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.detail(id, actor));
    }
    @PatchMapping("/{id}/assignee")
    public ApiResponse<TicketDtos.TicketView> assign(@PathVariable Long id, @Valid @RequestBody TicketDtos.AssignRequest request,
                                                       @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.assign(id, request, actor));
    }
    @PatchMapping("/{id}/status")
    public ApiResponse<TicketDtos.TicketView> status(@PathVariable Long id, @Valid @RequestBody TicketDtos.StatusRequest request,
                                                       @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.changeStatus(id, request, actor));
    }
    @PostMapping("/{id}/comments")
    public ApiResponse<TicketDtos.CommentView> comment(@PathVariable Long id, @Valid @RequestBody TicketDtos.CommentRequest request,
                                                          @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.addComment(id, request, actor));
    }
    @PostMapping("/{id}/worklogs")
    public ApiResponse<TicketDtos.WorklogView> worklog(@PathVariable Long id, @Valid @RequestBody TicketDtos.WorklogRequest request,
                                                         @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(ticketService.addWorklog(id, request, actor));
    }
}
