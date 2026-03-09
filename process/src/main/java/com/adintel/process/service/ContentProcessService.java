package com.adintel.process.service;

import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.domain.entity.RawArticle;

import java.util.List;

/**
 * 内容处理服务
 */
public interface ContentProcessService {
    
    /**
     * 处理单篇文章
     */
    NormalizedArticle process(RawArticle rawArticle);
    
    /**
     * 批量处理
     */
    List<NormalizedArticle> processBatch(List<RawArticle> rawArticles);
    
    /**
     * 检查是否重复
     */
    boolean isDuplicate(String contentHash);
    
    /**
     * 计算内容质量分
     */
    double calculateQualityScore(String content);
    
    /**
     * 提取关键词
     */
    List<String> extractKeywords(String content, int topN);
    
    /**
     * 计算阅读时间（分钟）
     */
    int estimateReadingTime(String content);
}
