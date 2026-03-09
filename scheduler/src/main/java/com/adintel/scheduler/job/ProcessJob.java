package com.adintel.scheduler.job;

import com.adintel.analysis.service.AiAnalysisService;
import com.adintel.domain.entity.AnalysisResult;
import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.infra.repository.AnalysisResultRepository;
import com.adintel.infra.repository.NormalizedArticleRepository;
import com.adintel.process.service.ArticleProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章处理和分析定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessJob {
    
    private final ArticleProcessService processService;
    private final AiAnalysisService analysisService;
    private final NormalizedArticleRepository normalizedArticleRepository;
    private final AnalysisResultRepository analysisResultRepository;
    
    /**
     * 处理原始文章 - 每10分钟执行一次
     */
    @Scheduled(fixedDelay = 600000)  // 10分钟
    public void processArticles() {
        log.info("开始处理原始文章...");
        
        try {
            int processed = processService.processPendingArticles(50);  // 每次处理50篇
            log.info("处理了 {} 篇原始文章", processed);
        } catch (Exception e) {
            log.error("处理文章失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * AI分析任务 - 每15分钟执行一次
     */
    @Scheduled(fixedDelay = 900000)  // 15分钟
    public void analyzeArticles() {
        log.info("开始AI分析文章...");
        
        // 获取待分析的文章（已标准化但未分析）
        Page<NormalizedArticle> page = normalizedArticleRepository.findTopQualityArticles(PageRequest.of(0, 20));
        List<NormalizedArticle> articles = page.getContent();
        
        int analyzed = 0;
        for (NormalizedArticle article : articles) {
            try {
                // 检查是否已分析
                List<AnalysisResult> existing = analysisResultRepository.findByArticleId(article.getArticleId());
                if (existing.size() >= 4) {  // 已有4种以上分析类型
                    continue;
                }
                
                // 执行全部分析
                analysisService.analyzeAll(article);
                analyzed++;
                
                // 控制速率，避免API限流
                Thread.sleep(1000);
                
            } catch (Exception e) {
                log.error("分析文章 [{}] 失败: {}", article.getArticleId(), e.getMessage());
            }
        }
        
        log.info("完成 {} 篇文章的AI分析", analyzed);
    }
}
