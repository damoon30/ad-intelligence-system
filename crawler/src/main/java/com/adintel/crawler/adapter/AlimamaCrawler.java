package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 阿里妈妈爬虫适配器
 */
@Slf4j
@Component
public class AlimamaCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "alimama";
    }
    
    @Override
    public String getSourceName() {
        return "阿里妈妈";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "alimama".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".news-list li, .article-item")
            .titleSelector("a, h3, .title")
            .linkSelector("a")
            .contentSelector(".content, .article-content")
            .timeSelector(".time, .date")
            .authorSelector(".source, .author")
            .build();
    }
}
