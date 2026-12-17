package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_notification")
public class Notification implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private Long userId;
    private String title;
    private String content;
    private Boolean readFlag;
    private LocalDateTime createdAt;
}
