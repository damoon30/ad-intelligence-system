package com.adintel.process.service;

/**
 * 文章处理服务
 */
public interface ArticleProcessService {
    
    /**
     * 处理待处理的原始文章
     * @param batchSize 批处理大小
     * @return 实际处理数量
     */
    int processPendingArticles(int batchSize);
    
    /**
     * 处理单篇文章
     */
    void processArticle(Long rawArticleId);
    
    /**
     * 重新处理失败的文章
     */
    int retryFailedArticles(int maxRetries);
}
