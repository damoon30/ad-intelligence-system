package com.adintel.report.service;

import com.adintel.domain.entity.ReportRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 报告服务
 */
public interface ReportService {
    
    /**
     * 生成日报
     */
    String generateDailyReport();
    
    /**
     * 生成周报
     */
    String generateWeeklyReport();
    
    /**
     * 生成自定义时间段报告
     */
    String generateCustomReport(LocalDateTime start, LocalDateTime end);
    
    /**
     * 获取报告内容
     */
    String getReportContent(String reportId);
    
    /**
     * 推送报告
     */
    boolean pushReport(String reportId);
    
    /**
     * 获取最近报告
     */
    List<ReportRecord> getRecentReports(int limit);
    
    /**
     * 获取报告统计
     */
    ReportStatistics getStatistics(LocalDateTime start, LocalDateTime end);
    
    /**
     * 报告统计DTO
     */
    class ReportStatistics {
        private int totalArticles;
        private int analyzedArticles;
        private double avgQualityScore;
        private List<String> topKeywords;
        private List<String> topCategories;
        
        // getters and setters
        public int getTotalArticles() { return totalArticles; }
        public void setTotalArticles(int totalArticles) { this.totalArticles = totalArticles; }
        public int getAnalyzedArticles() { return analyzedArticles; }
        public void setAnalyzedArticles(int analyzedArticles) { this.analyzedArticles = analyzedArticles; }
        public double getAvgQualityScore() { return avgQualityScore; }
        public void setAvgQualityScore(double avgQualityScore) { this.avgQualityScore = avgQualityScore; }
        public List<String> getTopKeywords() { return topKeywords; }
        public void setTopKeywords(List<String> topKeywords) { this.topKeywords = topKeywords; }
        public List<String> getTopCategories() { return topCategories; }
        public void setTopCategories(List<String> topCategories) { this.topCategories = topCategories; }
    }
}
