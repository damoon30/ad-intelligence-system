package com.adintel.analysis.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 情感分析结果
 */
@Data
@Builder
public class SentimentResult {
    private String overallSentiment;  // positive / neutral / negative
    private double score;             // -1.0 ~ 1.0
    private Map<String, Double> aspectSentiments;
    private List<String> positivePoints;
    private List<String> negativePoints;
}
