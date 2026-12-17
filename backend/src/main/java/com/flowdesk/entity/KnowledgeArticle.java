package com.flowdesk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("fd_knowledge_article")
public class KnowledgeArticle implements Serializable {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private String title;
    private String category;
    private String content;
    private String tags;
    private Boolean published;
    private Long authorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
