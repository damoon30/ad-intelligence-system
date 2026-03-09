package com.adintel.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 报告记录实体
 */
@Data
@Entity
@Table(name = "report_record")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "report_id", nullable = false, unique = true, length = 128)
    private String reportId;
    
    @Column(name = "report_type", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private ReportType reportType;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "article_count")
    private Integer articleCount;
    
    @Column(name = "file_path", length = 512)
    private String filePath;
    
    @Column(name = "file_format", length = 32)
    private String fileFormat;
    
    @Column(name = "status", length = 32)
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;
    
    @CreationTimestamp
    @Column(name = "generated_at", updatable = false)
    private LocalDateTime generatedAt;
    
    public enum ReportType {
        DAILY,    // 日报
        WEEKLY,   // 周报
        CUSTOM    // 自定义
    }
    
    public enum Status {
        GENERATING,  // 生成中
        COMPLETED,   // 已完成
        FAILED       // 失败
    }
}
