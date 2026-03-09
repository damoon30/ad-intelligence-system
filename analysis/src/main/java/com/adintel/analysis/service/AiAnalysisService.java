package com.adintel.analysis.service;

import com.adintel.domain.entity.AnalysisResult;
import com.adintel.domain.entity.NormalizedArticle;

import java.util.List;

/**
 * AI分析服务接口
 */
public interface AiAnalysisService {
    
    /**
     * 生成文章摘要
     */
    AnalysisResult summarize(NormalizedArticle article);
    
    /**
     * 分类文章
     */
    AnalysisResult classify(NormalizedArticle article);
    
    /**
     * 情感分析
     */
    AnalysisResult analyzeSentiment(NormalizedArticle article);
    
    /**
     * 影响分析
     */
    AnalysisResult analyzeImpact(NormalizedArticle article);
    
    /**
     * 实体识别
     */
    AnalysisResult extractEntities(NormalizedArticle article);
    
    /**
     * 主题提取
     */
    AnalysisResult extractTopics(NormalizedArticle article);
    
    /**
     * 执行全部分析
     */
    List<AnalysisResult> analyzeAll(NormalizedArticle article);
}
