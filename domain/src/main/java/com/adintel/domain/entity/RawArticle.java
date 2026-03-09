package com.adintel.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 原始文章实体
 */
@Data
@Entity
@Table(name = "raw_article", indexes = {
    @Index(name = "idx_task_id", columnList = "taskId"),
    @Index(name = "idx_source_code", columnList = "sourceCode"),
    @Index(name = "idx_process_status", columnList = "processStatus"),
    @Index(name = "idx_publish_time", columnList = "publishTime")
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawArticle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "article_id", nullable = false, unique = true, length = 128)
    private String articleId;
    
    @Column(name = "task_id", nullable = false, length = 64)
    private String taskId;
    
    @Column(name = "source_code", nullable = false, length = 64)
    private String sourceCode;
    
    @Column(name = "url", nullable = false, length = 2048)
    private String url;
    
    @Column(name = "title", length = 512)
    private String title;
    
    @Column(name = "raw_content", columnDefinition = "longtext")
    private String rawContent;
    
    @Column(name = "raw_text", columnDefinition = "longtext")
    private String rawText;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
    
    @Column(name = "author", length = 128)
    private String author;
    
    @Column(name = "lang", length = 16)
    private String lang = "zh";
    
    @Column(name = "content_type", length = 32)
    private String contentType = "HTML";
    
    @Column(name = "http_status")
    private Integer httpStatus = 200;
    
    @Column(name = "content_length")
    private Integer contentLength = 0;
    
    @Column(name = "crawl_time")
    private LocalDateTime crawlTime;
    
    @Column(name = "process_status", length = 32)
    @Enumerated(EnumType.STRING)
    private ProcessStatus processStatus = ProcessStatus.PENDING;
    
    @Column(name = "error_count")
    private Integer errorCount = 0;
    
    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;
    
    @Column(name = "metadata", columnDefinition = "json")
    private String metadata;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum ProcessStatus {
        PENDING,      // 待处理
        PROCESSING,   // 处理中
        DONE,         // 已完成
        ERROR         // 出错
    }
}
