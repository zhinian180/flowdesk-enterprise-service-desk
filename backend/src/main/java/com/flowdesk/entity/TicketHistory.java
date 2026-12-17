package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_ticket_history")
public class TicketHistory implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private Long ticketId;
    private Long operatorId;
    private String action;
    private String fromStatus;
    private String toStatus;
    private String detail;
    private LocalDateTime createdAt;
}
