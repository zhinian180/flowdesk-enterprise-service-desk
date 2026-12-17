package com.flowdesk.controller;

import com.flowdesk.dto.ApiResponse;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.security.LoginPrincipal;
import com.flowdesk.service.KnowledgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {
    private final KnowledgeService knowledgeService;
    @GetMapping
    public ApiResponse<List<OtherDtos.ArticleView>> search(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(knowledgeService.search(keyword));
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ApiResponse<OtherDtos.ArticleView> create(@Valid @RequestBody OtherDtos.CreateArticleRequest request,
                                                       @AuthenticationPrincipal LoginPrincipal actor) {
        return ApiResponse.ok(knowledgeService.create(request, actor.getId()));
    }
}
