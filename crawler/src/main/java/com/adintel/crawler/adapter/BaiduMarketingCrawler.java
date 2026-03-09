package com.adintel.crawler.adapter;

import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 百度营销爬虫适配器
 */
@Slf4j
@Component
public class BaiduMarketingCrawler extends AbstractJsoupCrawler {
    
    @Override
    public String getSourceCode() {
        return "baidu-marketing";
    }
    
    @Override
    public String getSourceName() {
        return "百度营销";
    }
    
    @Override
    public boolean supports(SourceConfig config) {
        return "baidu-marketing".equals(config.getSourceCode());
    }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".news-item, .list-item")
            .titleSelector("h4, .title, a")
            .linkSelector("a")
            .contentSelector(".content, .detail")
            .timeSelector(".time, .date")
            .authorSelector(".source")
            .build();
    }
}
