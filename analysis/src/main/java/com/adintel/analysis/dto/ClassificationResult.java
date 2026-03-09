package com.adintel.analysis.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 分类分析结果
 */
@Data
@Builder
public class ClassificationResult {
    private String primaryCategory;
    private List<String> secondaryCategories;
    private List<String> tags;
    private double confidence;
}
