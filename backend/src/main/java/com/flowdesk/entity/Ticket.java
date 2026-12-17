package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_ticket")
public class Ticket implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private String ticketNo;
    private String subject;
    private String description;
    private String category;
    private String priority;
    private String status;
    private Long requesterId;
    private Long assigneeId;
    private LocalDateTime responseDueAt;
    private LocalDateTime resolveDueAt;
    private LocalDateTime firstRespondedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
