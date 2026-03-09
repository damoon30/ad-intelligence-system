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
 * 标准化文章实体
 */
@Data
@Entity
@Table(name = "normalized_article", indexes = {
    @Index(name = "idx_raw_article_id", columnList = "rawArticleId"),
    @Index(name = "idx_content_hash", columnList = "contentHash"),
    @Index(name = "idx_is_duplicate", columnList = "isDuplicate"),
    @Index(name = "idx_publish_time", columnList = "publishTime")
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NormalizedArticle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "raw_article_id", nullable = false)
    private Long rawArticleId;
    
    @Column(name = "article_id", nullable = false, unique = true, length = 128)
    private String articleId;
    
    @Column(name = "source_code", nullable = false, length = 64)
    private String sourceCode;
    
    @Column(name = "url", nullable = false, length = 2048)
    private String url;
    
    @Column(name = "title", nullable = false, length = 512)
    private String title;
    
    @Column(name = "clean_content", columnDefinition = "longtext")
    private String cleanContent;
    
    @Column(name = "summary", columnDefinition = "text")
    private String summary;
    
    @Column(name = "keywords", columnDefinition = "json")
    private String keywords;
    
    @Column(name = "entities", columnDefinition = "json")
    private String entities;
    
    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;
    
    @Column(name = "url_hash", nullable = false, length = 64)
    private String urlHash;
    
    @Column(name = "semantic_hash", length = 64)
    private String semanticHash;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
    
    @Column(name = "normalized_at")
    private LocalDateTime normalizedAt;
    
    @Column(name = "is_duplicate")
    private Boolean isDuplicate = false;
    
    @Column(name = "duplicate_of", length = 128)
    private String duplicateOf;
    
    @Column(name = "quality_score", precision = 3, scale = 2)
    private BigDecimal qualityScore = BigDecimal.ZERO;
    
    @Column(name = "language", length = 16)
    private String language = "zh";
    
    @Column(name = "word_count")
    private Integer wordCount = 0;
    
    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes = 0;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
