package com.adintel.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 来源配置实体
 */
@Data
@Entity
@Table(name = "source_config")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SourceConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "source_code", nullable = false, unique = true, length = 64)
    private String sourceCode;
    
    @Column(name = "source_name", nullable = false, length = 128)
    private String sourceName;
    
    @Column(name = "base_url", nullable = false, length = 512)
    private String baseUrl;
    
    @Column(name = "list_url", length = 512)
    private String listUrl;
    
    @Column(name = "enabled")
    private Boolean enabled = true;
    
    @Column(name = "priority")
    private Integer priority = 100;
    
    @Column(name = "config_json", columnDefinition = "json")
    private String configJson;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
