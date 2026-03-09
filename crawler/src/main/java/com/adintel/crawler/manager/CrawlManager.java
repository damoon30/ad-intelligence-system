package com.adintel.crawler.manager;

import com.adintel.crawler.spi.CrawlerAdapter;
import com.adintel.domain.entity.RawArticle;
import com.adintel.domain.entity.SourceConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 爬虫管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlManager {
    
    private final List<CrawlerAdapter> crawlers;
    
    private Map<String, CrawlerAdapter> getCrawlerMap() {
        return crawlers.stream()
            .collect(Collectors.toMap(CrawlerAdapter::getSourceCode, c -> c));
    }
    
    /**
     * 抓取指定来源
     */
    public List<RawArticle> crawlSource(SourceConfig config, String taskId) {
        CrawlerAdapter crawler = getCrawlerMap().get(config.getSourceCode());
        
        if (crawler == null) {
            throw new RuntimeException("未找到爬虫适配器: " + config.getSourceCode());
        }
        
        log.info("开始抓取来源 [{}]: {}", config.getSourceCode(), config.getSourceName());
        
        // 抓取列表
        List<RawArticle> list = crawler.crawlList(config, taskId);
        log.info("来源 [{}] 抓取列表完成: {} 篇文章", config.getSourceCode(), list.size());
        
        // 抓取详情（限制数量，避免超时）
        List<RawArticle> detailed = new ArrayList<>();
        int limit = Math.min(list.size(), config.getMaxArticles() != null ? config.getMaxArticles() : 20);
        
        for (int i = 0; i < limit; i++) {
            RawArticle article = list.get(i);
            try {
                RawArticle detailedArticle = crawler.crawlDetail(article, config);
                detailed.add(detailedArticle);
                
                //  polite delay
                Thread.sleep(500);
                
            } catch (Exception e) {
                log.warn("抓取详情失败 [{}]: {}", article.getUrl(), e.getMessage());
                article.setProcessStatus(RawArticle.ProcessStatus.ERROR);
                article.setLastError(e.getMessage());
                detailed.add(article);
            }
        }
        
        log.info("来源 [{}] 抓取详情完成: {} 篇文章", config.getSourceCode(), detailed.size());
        return detailed;
    }
    
    /**
     * 测试来源连通性
     */
    public boolean testSource(SourceConfig config) {
        CrawlerAdapter crawler = getCrawlerMap().get(config.getSourceCode());
        if (crawler == null) {
            return false;
        }
        return crawler.testConnection(config);
    }
}
