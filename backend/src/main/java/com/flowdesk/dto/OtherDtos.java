package com.flowdesk.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class OtherDtos {
    private OtherDtos() { }
    public record CreateUserRequest(@NotBlank @Size(min=3,max=50) String username,
                                    @NotBlank @Size(min=8,max=72) String password,
                                    @NotBlank String displayName, String email,
                                    @NotBlank @Pattern(regexp="ADMIN|AGENT|REQUESTER") String role) { }
    public record UserView(@JsonSerialize(using=ToStringSerializer.class) Long id,
                           String username, String displayName, String email, String role, boolean enabled) { }
    public record CreateArticleRequest(@NotBlank @Size(max=180) String title,
                                       @NotBlank String category, @NotBlank String content,
                                       String tags, boolean published) { }
    public record ArticleView(@JsonSerialize(using=ToStringSerializer.class) Long id,
                              String title, String category, String content, String tags, boolean published,
                              @JsonSerialize(using=ToStringSerializer.class) Long authorId,
                              LocalDateTime updatedAt) implements java.io.Serializable { }
    public record NotificationView(@JsonSerialize(using=ToStringSerializer.class) Long id,
                                   String title, String content, boolean read, LocalDateTime createdAt) { }
    public record DashboardView(long total, long open, long inProgress, long resolved,
                                long closed, long responseBreaches, long resolutionBreaches,
                                Map<String, Long> statusDistribution,
                                List<DailyCount> createdTrend, List<PriorityCount> priorityDistribution) { }
    public record DailyCount(String date, long count) { }
    public record PriorityCount(String priority, long count) { }
}
