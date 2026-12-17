package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_user")
public class User implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private String username;
    private String password;
    private String displayName;
    private String email;
    private String role;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
