package com.adintel.web.controller;

import com.adintel.domain.entity.ReportRecord;
import com.adintel.report.service.ReportService;
import com.adintel.scheduler.job.CrawlJob;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 报告API控制器
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    private final CrawlJob crawlJob;
    
    /**
     * 获取报告内容
     */
    @GetMapping("/{reportId}")
    public ResponseEntity<String> getReport(@PathVariable String reportId) {
        try {
            String content = reportService.getReportContent(reportId);
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 手动触发抓取
     */
    @PostMapping("/crawl")
    public ResponseEntity<Map<String, String>> manualCrawl() {
        Map<String, String> result = new HashMap<>();
        try {
            crawlJob.manualCrawl();
            result.put("status", "success");
            result.put("message", "抓取任务已启动");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
    
    /**
     * 生成自定义报告
     */
    @PostMapping("/custom")
    public ResponseEntity<Map<String, Object>> generateCustomReport(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String keyword) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            if (startDate == null) startDate = LocalDate.now().minusDays(7);
            if (endDate == null) endDate = LocalDate.now();
            
            ReportRecord report = reportService.generateCustomReport(startDate, endDate, keyword);
            
            result.put("status", "success");
            result.put("reportId", report.getReportId());
            result.put("title", report.getTitle());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}
