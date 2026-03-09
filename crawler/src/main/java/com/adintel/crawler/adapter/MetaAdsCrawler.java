package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Meta Ads News 爬虫适配器
 */
@Slf4j
@Component
public class MetaAdsCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "meta-ads-news";
    }
    
    @Override
    public String getSourceName() {
        return "Meta Ads News";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "meta-ads-news".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".news-item, article, .blog-card")
            .titleSelector("h3, h2, .title")
            .linkSelector("a")
            .contentSelector(".content, .article-content, main")
            .timeSelector("time, .timestamp, .date")
            .authorSelector(".author")
            .build();
    }
}
