package com.adintel.scheduler.job;

import com.adintel.analysis.service.AiAnalysisService;
import com.adintel.crawler.spi.CrawlerAdapter;
import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.domain.entity.RawArticle;
import com.adintel.domain.entity.ReportRecord;
import com.adintel.domain.entity.SourceConfig;
import com.adintel.infra.repository.*;
import com.adintel.process.service.ContentProcessService;
import com.adintel.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlAndAnalysisJob {
    
    private final List<CrawlerAdapter> crawlers;
    private final RawArticleRepository rawArticleRepository;
    private final NormalizedArticleRepository normalizedArticleRepository;
    private final SourceConfigRepository sourceConfigRepository;
    private final ContentProcessService contentProcessService;
    private final AiAnalysisService aiAnalysisService;
    private final ReportService reportService;
    
    /**
     * 每小时抓取一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void crawlHourly() {
        log.info("开始定时抓取任务...");
        String taskId = "CRAWL_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        List<SourceConfig> enabledSources = sourceConfigRepository.findByEnabledTrue();
        
        for (SourceConfig source : enabledSources) {
            try {
                CrawlerAdapter crawler = crawlers.stream()
                    .filter(c -> c.supports(source))
                    .findFirst()
                    .orElse(null);
                
                if (crawler == null) {
                    log.warn("未找到适配器: {}", source.getSourceCode());
                    continue;
                }
                
                log.info("抓取来源: {}", source.getSourceName());
                List<RawArticle> articles = crawler.crawlList(source, taskId);
                
                // 保存原始文章
                int saved = 0;
                for (RawArticle article : articles) {
                    if (!rawArticleRepository.existsById(article.getId())) {
                        rawArticleRepository.save(article);
                        saved++;
                    }
                }
                
                log.info("来源 {} 抓取完成，新增 {} 篇文章", source.getSourceName(), saved);
                
            } catch (Exception e) {
                log.error("抓取来源 {} 失败: {}", source.getSourceName(), e.getMessage(), e);
            }
        }
        
        log.info("定时抓取任务完成");
    }
    
    /**
     * 每30分钟处理一次待处理文章
     */
    @Scheduled(cron = "0 */30 * * * ?")
    @Transactional
    public void processPendingArticles() {
        log.info("开始处理待处理文章...");
        
        List<RawArticle> pendingArticles = rawArticleRepository.findByProcessStatus(RawArticle.ProcessStatus.PENDING);
        
        for (RawArticle raw : pendingArticles) {
            try {
                // 更新状态
                raw.setProcessStatus(RawArticle.ProcessStatus.PROCESSING);
                rawArticleRepository.save(raw);
                
                // 抓取详情（如果还没有内容）
                // TODO: 抓取详情逻辑
                
                // 处理内容
                NormalizedArticle normalized = contentProcessService.process(raw);
                
                // AI分析
                if (!normalized.getIsDuplicate()) {
                    aiAnalysisService.analyzeAll(normalized);
                }
                
                // 更新状态
                raw.setProcessStatus(RawArticle.ProcessStatus.DONE);
                rawArticleRepository.save(raw);
                
            } catch (Exception e) {
                log.error("处理文章失败 [{}]: {}", raw.getArticleId(), e.getMessage());
                raw.setProcessStatus(RawArticle.ProcessStatus.ERROR);
                raw.setLastError(e.getMessage());
                raw.setErrorCount(raw.getErrorCount() + 1);
                rawArticleRepository.save(raw);
            }
        }
        
        log.info("处理完成，处理了 {} 篇文章", pendingArticles.size());
    }
    
    /**
     * 每日8点生成日报
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void generateDailyReport() {
        log.info("开始生成日报...");
        
        try {
            String reportId = reportService.generateDailyReport();
            log.info("日报生成完成: {}", reportId);
        } catch (Exception e) {
            log.error("生成日报失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 每周一9点生成周报
     */
    @Scheduled(cron = "0 0 9 ? * MON")
    public void generateWeeklyReport() {
        log.info("开始生成周报...");
        
        try {
            String reportId = reportService.generateWeeklyReport();
            log.info("周报生成完成: {}", reportId);
        } catch (Exception e) {
            log.error("生成周报失败: {}", e.getMessage(), e);
        }
    }
}
