package com.adintel.analysis.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 影响分析结果
 */
@Data
@Builder
public class ImpactResult {
    private String impactLevel;      // high / medium / low
    private List<String> affectedAreas;
    private List<String> targetAudience;
    private String urgency;
    private String businessImplication;
}
