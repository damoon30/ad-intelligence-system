package com.adintel.crawler.spi;

import com.adintel.domain.entity.RawArticle;
import com.adintel.domain.entity.SourceConfig;

import java.util.List;

/**
 * 爬虫适配器接口
 * 所有抓取来源必须实现此接口
 */
public interface CrawlerAdapter {
    
    /**
     * 获取来源编码
     */
    String getSourceCode();
    
    /**
     * 获取来源名称
     */
    String getSourceName();
    
    /**
     * 是否支持该来源
     */
    boolean supports(SourceConfig config);
    
    /**
     * 抓取文章列表
     * 
     * @param config 来源配置
     * @param taskId 任务ID
     * @return 文章列表
     */
    List<RawArticle> crawlList(SourceConfig config, String taskId);
    
    /**
     * 抓取文章详情
     * 
     * @param article 文章对象（包含URL）
     * @param config 来源配置
     * @return 填充详情后的文章
     */
    RawArticle crawlDetail(RawArticle article, SourceConfig config);
    
    /**
     * 测试连接
     * 
     * @param config 来源配置
     * @return 是否连接成功
     */
    boolean testConnection(SourceConfig config);
}
