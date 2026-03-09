package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Google Ads Blog 爬虫适配器
 */
@Slf4j
@Component
public class GoogleAdsCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "google-ads-blog";
    }
    
    @Override
    public String getSourceName() {
        return "Google Ads Blog";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "google-ads-blog".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector("article.blog-post")
            .titleSelector("h2 a, h1")
            .linkSelector("h2 a, a[rel=\"bookmark\"]")
            .contentSelector(".content, .post-content, article")
            .timeSelector("time, .date")
            .authorSelector(".author, [rel=\"author\"]")
            .build();
    }
}
