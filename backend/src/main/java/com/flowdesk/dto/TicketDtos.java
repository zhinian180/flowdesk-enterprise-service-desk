package com.flowdesk.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public final class TicketDtos {
    private TicketDtos() { }
    public record CreateRequest(@NotBlank @Size(max=160) String subject,
                                @NotBlank @Size(max=5000) String description,
                                @NotBlank String category,
                                @NotBlank @Pattern(regexp="LOW|MEDIUM|HIGH|URGENT") String priority) { }
    public record AssignRequest(@NotNull Long assigneeId) { }
    public record StatusRequest(@NotBlank String status, String note) { }
    public record CommentRequest(@NotBlank @Size(max=3000) String content, Boolean internalNote) { }
    public record WorklogRequest(@Min(1) @Max(1440) int minutes, @NotBlank @Size(max=500) String description) { }
    public record TicketView(Long id, String ticketNo, String subject, String description, String category,
                             String priority, String status, Long requesterId, String requesterName,
                             Long assigneeId, String assigneeName, LocalDateTime responseDueAt,
                             LocalDateTime resolveDueAt, LocalDateTime firstRespondedAt,
                             LocalDateTime resolvedAt, LocalDateTime createdAt, LocalDateTime updatedAt,
                             boolean responseBreached, boolean resolutionBreached) { }
    public record CommentView(Long id, Long authorId, String authorName, String content,
                              boolean internalNote, LocalDateTime createdAt) { }
    public record HistoryView(Long id, Long operatorId, String operatorName, String action,
                              String fromStatus, String toStatus, String detail, LocalDateTime createdAt) { }
    public record WorklogView(Long id, Long userId, String userName, int minutes,
                              String description, LocalDateTime createdAt) { }
    public record DetailResponse(TicketView ticket, List<CommentView> comments,
                                 List<HistoryView> history, List<WorklogView> worklogs) { }
    public record PageResponse<T>(List<T> records, long total, long page, long size, long pages) { }
}
