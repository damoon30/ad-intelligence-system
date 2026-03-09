package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 巨量引擎爬虫适配器
 */
@Slf4j
@Component
public class OceanEngineCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "oceanengine";
    }
    
    @Override
    public String getSourceName() {
        return "巨量引擎";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "oceanengine".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".news-item, .article-item, li")
            .titleSelector("h3, .title, a")
            .linkSelector("a")
            .contentSelector(".content, .article-content, .detail-content")
            .timeSelector(".time, .date, span")
            .authorSelector(".source, .author")
            .build();
    }
}
