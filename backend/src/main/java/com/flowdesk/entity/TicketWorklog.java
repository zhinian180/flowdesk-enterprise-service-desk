package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_ticket_worklog")
public class TicketWorklog implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private Long ticketId;
    private Long userId;
    private Integer minutes;
    private String description;
    private LocalDateTime createdAt;
}
