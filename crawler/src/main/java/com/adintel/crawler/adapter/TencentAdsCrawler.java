package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 腾讯广告爬虫适配器
 */
@Slf4j
@Component
public class TencentAdsCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "tencent-ads";
    }
    
    @Override
    public String getSourceName() {
        return "腾讯广告";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "tencent-ads".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".news-list li, .article-list .item")
            .titleSelector("a, h4, .title")
            .linkSelector("a")
            .contentSelector(".content, .article-detail")
            .timeSelector(".time, .date")
            .build();
    }
}
