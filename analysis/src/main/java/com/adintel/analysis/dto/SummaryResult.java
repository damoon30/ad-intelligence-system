package com.adintel.analysis.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 摘要分析结果
 */
@Data
@Builder
public class SummaryResult {
    private String summary;
    private List<String> keyPoints;
    private String readingRecommendation;
}
