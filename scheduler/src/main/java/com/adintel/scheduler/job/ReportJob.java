package com.adintel.scheduler.job;

import com.adintel.domain.entity.ReportRecord;
import com.adintel.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 报告生成定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportJob {
    
    private final ReportService reportService;
    
    /**
     * 生成每日报告 - 早上9点执行（抓取后1小时）
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void generateDailyReport() {
        log.info("开始生成每日报告...");
        
        try {
            ReportRecord report = reportService.generateDailyReport(LocalDate.now());
            log.info("每日报告生成完成: {}", report.getReportId());
            
            // 推送报告
            reportService.pushReport(report.getReportId());
            
        } catch (Exception e) {
            log.error("生成每日报告失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 生成每周报告 - 每周一早上10点执行
     */
    @Scheduled(cron = "${report.weekly-cron:0 0 10 ? * MON}")
    public void generateWeeklyReport() {
        log.info("开始生成每周报告...");
        
        try {
            ReportRecord report = reportService.generateWeeklyReport();
            log.info("每周报告生成完成: {}", report.getReportId());
            
            // 推送报告
            reportService.pushReport(report.getReportId());
            
        } catch (Exception e) {
            log.error("生成每周报告失败: {}", e.getMessage(), e);
        }
    }
}
