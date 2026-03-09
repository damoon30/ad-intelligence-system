package com.adintel.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分析结果实体
 */
@Data
@Entity
@Table(name = "analysis_result", indexes = {
    @Index(name = "idx_analysis_type", columnList = "analysisType"),
    @Index(name = "idx_created_at", columnList = "createdAt")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_article_type", columnNames = {"article_id", "analysis_type"})
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "article_id", nullable = false, length = 128)
    private String articleId;
    
    @Column(name = "analysis_type", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    private AnalysisType analysisType;
    
    @Column(name = "model_name", length = 64)
    private String modelName;
    
    @Column(name = "input_tokens")
    private Integer inputTokens = 0;
    
    @Column(name = "output_tokens")
    private Integer outputTokens = 0;
    
    @Column(name = "result", nullable = false, columnDefinition = "json")
    private String result;
    
    @Column(name = "confidence", precision = 3, scale = 2)
    private BigDecimal confidence = BigDecimal.ZERO;
    
    @Column(name = "processing_time_ms")
    private Integer processingTimeMs = 0;
    
    @Column(name = "retry_count")
    private Integer retryCount = 0;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum AnalysisType {
        SUMMARY,        // 摘要
        CLASSIFICATION, // 分类
        SENTIMENT,      // 情绪分析
        IMPACT,         // 影响分析
        ENTITY,         // 实体识别
        TOPIC           // 主题提取
    }
}
