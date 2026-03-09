package com.adintel.report.service.impl;

import com.adintel.analysis.dto.ClassificationResult;
import com.adintel.domain.entity.AnalysisResult;
import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.domain.entity.ReportRecord;
import com.adintel.infra.repository.AnalysisResultRepository;
import com.adintel.infra.repository.NormalizedArticleRepository;
import com.adintel.infra.repository.ReportRecordRepository;
import com.adintel.report.service.ReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报告服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    
    private final NormalizedArticleRepository articleRepository;
    private final AnalysisResultRepository analysisResultRepository;
    private final ReportRecordRepository reportRecordRepository;
    private final ObjectMapper objectMapper;
    
    @Value("${report.output-path:/app/reports}")
    private String outputPath;
    
    @Override
    @Transactional
    public String generateDailyReport() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        
        return generateReport(start, end, ReportRecord.ReportType.DAILY);
    }
    
    @Override
    @Transactional
    public String generateWeeklyReport() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDateTime start = monday.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        
        return generateReport(start, end, ReportRecord.ReportType.WEEKLY);
    }
    
    @Override
    @Transactional
    public String generateCustomReport(LocalDateTime start, LocalDateTime end) {
        return generateReport(start, end, ReportRecord.ReportType.CUSTOM);
    }
    
    private String generateReport(LocalDateTime start, LocalDateTime end, ReportRecord.ReportType type) {
        String reportId = type.name() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        
        try {
            // 获取数据
            List<NormalizedArticle> articles = articleRepository.findNonDuplicatesByTimeRange(start, end);
            
            if (articles.isEmpty()) {
                log.warn("时间段内无数据: {} - {}", start, end);
                return null;
            }
            
            // 获取分析结果
            Map<String, List<AnalysisResult>> analysisMap = new HashMap<>();
            for (NormalizedArticle article : articles) {
                List<AnalysisResult> results = analysisResultRepository.findByArticleId(article.getArticleId());
                analysisMap.put(article.getArticleId(), results);
            }
            
            // 生成报告内容
            String markdown = buildMarkdownReport(start, end, articles, analysisMap, type);
            
            // 保存文件
            String fileName = reportId + ".md";
            String filePath = saveReportFile(fileName, markdown);
            
            // 保存记录
            ReportRecord record = ReportRecord.builder()
                .reportId(reportId)
                .reportType(type)
                .startTime(start)
                .endTime(end)
                .articleCount(articles.size())
                .filePath(filePath)
                .fileFormat("markdown")
                .status(ReportRecord.Status.COMPLETED)
                .generatedAt(LocalDateTime.now())
                .build();
            
            reportRecordRepository.save(record);
            
            log.info("报告生成完成: {}", reportId);
            return reportId;
            
        } catch (Exception e) {
            log.error("生成报告失败: {}", e.getMessage(), e);
            
            // 保存失败记录
            ReportRecord record = ReportRecord.builder()
                .reportId(reportId)
                .reportType(type)
                .startTime(start)
                .endTime(end)
                .status(ReportRecord.Status.FAILED)
                .errorMessage(e.getMessage())
                .generatedAt(LocalDateTime.now())
                .build();
            
            reportRecordRepository.save(record);
            
            return null;
        }
    }
    
    @Override
    public String getReportContent(String reportId) {
        try {
            Optional<ReportRecord> recordOpt = reportRecordRepository.findByReportId(reportId);
            if (recordOpt.isEmpty()) {
                return null;
            }
            
            ReportRecord record = recordOpt.get();
            return Files.readString(Paths.get(record.getFilePath()));
            
        } catch (Exception e) {
            log.error("读取报告失败 [{}]: {}", reportId, e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean pushReport(String reportId) {
        // TODO: 实现推送逻辑（飞书/邮件/微信）
        log.info("推送报告: {}", reportId);
        return true;
    }
    
    @Override
    public List<ReportRecord> getRecentReports(int limit) {
        return reportRecordRepository.findTop10ByOrderByGeneratedAtDesc()
            .stream()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    @Override
    public ReportStatistics getStatistics(LocalDateTime start, LocalDateTime end) {
        List<NormalizedArticle> articles = articleRepository.findNonDuplicatesByTimeRange(start, end);
        
        ReportStatistics stats = new ReportStatistics();
        stats.setTotalArticles(articles.size());
        
        // 计算平均质量分
        double avgQuality = articles.stream()
            .mapToDouble(a -> a.getQualityScore() != null ? a.getQualityScore().doubleValue() : 0)
            .average()
            .orElse(0);
        stats.setAvgQualityScore(avgQuality);
        
        // 统计关键词
        Map<String, Long> keywordCount = new HashMap<>();
        for (NormalizedArticle article : articles) {
            if (article.getKeywords() != null) {
                try {
                    List<String> keywords = objectMapper.readValue(article.getKeywords(), List.class);
                    for (String kw : keywords) {
                        keywordCount.merge(kw, 1L, Long::sum);
                    }
                } catch (Exception ignored) {}
            }
        }
        
        List<String> topKeywords = keywordCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
        stats.setTopKeywords(topKeywords);
        
        return stats;
    }
    
    // ========== 私有方法 ==========
    
    private String buildMarkdownReport(LocalDateTime start, LocalDateTime end,
                                      List<NormalizedArticle> articles,
                                      Map<String, List<AnalysisResult>> analysisMap,
                                      ReportRecord.ReportType type) {
        StringBuilder md = new StringBuilder();
        
        // 标题
        String periodStr = type == ReportRecord.ReportType.DAILY 
            ? start.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"))
            : start.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")) + " - " + 
              end.minusDays(1).format(DateTimeFormatter.ofPattern("MM月dd日"));
        
        md.append("# 广告行业资讯").append(type == ReportRecord.ReportType.DAILY ? "日报" : "周报").append("\n\n");
        md.append("**报告周期：** ").append(periodStr).append("\n\n");
        md.append("---\n\n");
        
        // 统计概览
        md.append("## 📊 统计概览\n\n");
        md.append("- **收录文章数：** ").append(articles.size()).append(" 篇\n");
        md.append("- **平均质量分：** ").append(String.format("%.2f", calculateAvgQuality(articles))).append("\n");
        md.append("- **生成时间：** ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n\n");
        
        // 热门关键词
        md.append("## 🔥 热门关键词\n\n");
        List<String> topKeywords = extractTopKeywords(articles, 15);
        md.append(String.join("、", topKeywords)).append("\n\n");
        
        // 重点文章
        md.append("## 📰 重点资讯\n\n");
        
        // 按质量分排序取前10
        articles.stream()
            .sorted((a, b) -> {
                BigDecimal qa = a.getQualityScore() != null ? a.getQualityScore() : BigDecimal.ZERO;
                BigDecimal qb = b.getQualityScore() != null ? b.getQualityScore() : BigDecimal.ZERO;
                return qb.compareTo(qa);
            })
            .limit(10)
            .forEach(article -> {
                md.append("### ").append(article.getTitle()).append("\n\n");
                md.append("- **来源：** ").append(article.getSourceCode()).append("\n");
                md.append("- **时间：** ").append(article.getPublishTime() != null 
                    ? article.getPublishTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    : "未知").append("\n");
                
                if (article.getSummary() != null) {
                    md.append("- **摘要：** ").append(article.getSummary()).append("\n");
                }
                
                // 添加分析结果
                List<AnalysisResult> analysis = analysisMap.getOrDefault(article.getArticleId(), Collections.emptyList());
                analysis.forEach(a -> {
                    md.append("- **").append(getAnalysisTypeName(a.getAnalysisType())).append("：** ");
                    md.append(truncate(a.getResult(), 100)).append("\n");
                });
                
                md.append("- **链接：** ").append(article.getUrl()).append("\n\n");
                md.append("---\n\n");
            });
        
        // 页脚
        md.append("\n*本报告由 Ad Intelligence System 自动生成*\n");
        
        return md.toString();
    }
    
    private String saveReportFile(String fileName, String content) throws Exception {
        File dir = new File(outputPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String filePath = outputPath + File.separator + fileName;
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(content);
        }
        
        return filePath;
    }
    
    private double calculateAvgQuality(List<NormalizedArticle> articles) {
        return articles.stream()
            .mapToDouble(a -> a.getQualityScore() != null ? a.getQualityScore().doubleValue() : 0)
            .average()
            .orElse(0);
    }
    
    private List<String> extractTopKeywords(List<NormalizedArticle> articles, int limit) {
        Map<String, Integer> keywordCount = new HashMap<>();
        
        for (NormalizedArticle article : articles) {
            if (article.getKeywords() != null) {
                try {
                    List<String> keywords = objectMapper.readValue(article.getKeywords(), List.class);
                    for (String kw : keywords) {
                        keywordCount.merge(kw, 1, Integer::sum);
                    }
                } catch (Exception ignored) {}
            }
        }
        
        return keywordCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    private String getAnalysisTypeName(AnalysisResult.AnalysisType type) {
        return switch (type) {
            case SUMMARY -> "摘要";
            case CLASSIFICATION -> "分类";
            case SENTIMENT -> "情感";
            case IMPACT -> "影响";
            case ENTITY -> "实体";
            case TOPIC -> "主题";
        };
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }
}
