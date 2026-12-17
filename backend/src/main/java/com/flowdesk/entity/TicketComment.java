package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_ticket_comment")
public class TicketComment implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private Long ticketId;
    private Long authorId;
    private String content;
    private Boolean internalNote;
    private LocalDateTime createdAt;
}
