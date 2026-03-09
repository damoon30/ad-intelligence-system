package com.adintel.scheduler.job;

import com.adintel.crawler.manager.CrawlManager;
import com.adintel.domain.entity.RawArticle;
import com.adintel.domain.entity.SourceConfig;
import com.adintel.infra.repository.RawArticleRepository;
import com.adintel.infra.repository.SourceConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 文章抓取定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlJob {
    
    private final CrawlManager crawlManager;
    private final SourceConfigRepository sourceConfigRepository;
    private final RawArticleRepository rawArticleRepository;
    
    /**
     * 每日抓取任务 - 早上8点执行
     */
    @Scheduled(cron = "${report.daily-cron:0 0 8 * * ?}")
    public void dailyCrawl() {
        String taskId = "DAILY-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        log.info("[{}] 开始每日抓取任务", taskId);
        
        executeCrawl(taskId);
        
        log.info("[{}] 每日抓取任务完成", taskId);
    }
    
    /**
     * 手动触发抓取
     */
    public void manualCrawl() {
        String taskId = "MANUAL-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("[{}] 开始手动抓取任务", taskId);
        
        executeCrawl(taskId);
        
        log.info("[{}] 手动抓取任务完成", taskId);
    }
    
    private void executeCrawl(String taskId) {
        // 获取启用的来源
        List<SourceConfig> sources = sourceConfigRepository.findByEnabledTrue();
        
        if (sources.isEmpty()) {
            log.warn("没有启用的抓取来源");
            return;
        }
        
        int totalInserted = 0;
        
        for (SourceConfig source : sources) {
            try {
                log.info("[{}] 开始抓取来源: {}", taskId, source.getSourceName());
                
                List<RawArticle> articles = crawlManager.crawlSource(source, taskId);
                
                // 去重后保存
                int inserted = 0;
                for (RawArticle article : articles) {
                    if (!rawArticleRepository.existsById(article.getId())) {
                        rawArticleRepository.save(article);
                        inserted++;
                    }
                }
                
                totalInserted += inserted;
                log.info("[{}] 来源 {} 抓取完成: {} 篇新文章", taskId, source.getSourceName(), inserted);
                
            } catch (Exception e) {
                log.error("[{}] 抓取来源 {} 失败: {}", taskId, source.getSourceName(), e.getMessage(), e);
            }
        }
        
        log.info("[{}] 抓取任务完成，共 {} 篇新文章", taskId, totalInserted);
    }
}
