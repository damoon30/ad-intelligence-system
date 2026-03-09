package com.adintel.analysis.service.impl;

import com.adintel.analysis.dto.*;
import com.adintel.analysis.service.AiAnalysisService;
import com.adintel.domain.entity.AnalysisResult;
import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.infra.llm.LlmClient;
import com.adintel.infra.llm.LlmRequest;
import com.adintel.infra.llm.LlmResponse;
import com.adintel.infra.repository.AnalysisResultRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AI分析服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAnalysisServiceImpl implements AiAnalysisService {
    
    private final LlmClient llmClient;
    private final AnalysisResultRepository analysisResultRepository;
    private final ObjectMapper objectMapper;
    
    private static final String SYSTEM_PROMPT_TEMPLATE = """
        你是一位专业的广告行业分析师。请对提供的文章进行深入分析。
        分析要求：
        1. 提取核心观点和关键信息
        2. 识别涉及的公司、产品、技术
        3. 评估对广告行业的影响程度
        4. 保持客观中立，不添加个人偏见
        5. 输出格式为JSON
        """;
    
    @Override
    @Transactional
    public AnalysisResult summarize(NormalizedArticle article) {
        String prompt = buildSummaryPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.SUMMARY, prompt);
    }
    
    @Override
    @Transactional
    public AnalysisResult classify(NormalizedArticle article) {
        String prompt = buildClassificationPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.CLASSIFICATION, prompt);
    }
    
    @Override
    @Transactional
    public AnalysisResult analyzeSentiment(NormalizedArticle article) {
        String prompt = buildSentimentPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.SENTIMENT, prompt);
    }
    
    @Override
    @Transactional
    public AnalysisResult analyzeImpact(NormalizedArticle article) {
        String prompt = buildImpactPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.IMPACT, prompt);
    }
    
    @Override
    @Transactional
    public AnalysisResult extractEntities(NormalizedArticle article) {
        String prompt = buildEntityPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.ENTITY, prompt);
    }
    
    @Override
    @Transactional
    public AnalysisResult extractTopics(NormalizedArticle article) {
        String prompt = buildTopicPrompt(article);
        return executeAnalysis(article, AnalysisResult.AnalysisType.TOPIC, prompt);
    }
    
    @Override
    @Transactional
    public List<AnalysisResult> analyzeAll(NormalizedArticle article) {
        List<AnalysisResult> results = new ArrayList<>();
        
        // 检查是否已存在分析结果
        if (!hasAnalysis(article.getArticleId(), AnalysisResult.AnalysisType.SUMMARY)) {
            results.add(summarize(article));
        }
        if (!hasAnalysis(article.getArticleId(), AnalysisResult.AnalysisType.CLASSIFICATION)) {
            results.add(classify(article));
        }
        if (!hasAnalysis(article.getArticleId(), AnalysisResult.AnalysisType.SENTIMENT)) {
            results.add(analyzeSentiment(article));
        }
        if (!hasAnalysis(article.getArticleId(), AnalysisResult.AnalysisType.IMPACT)) {
            results.add(analyzeImpact(article));
        }
        if (!hasAnalysis(article.getArticleId(), AnalysisResult.AnalysisType.ENTITY)) {
            results.add(extractEntities(article));
        }
        
        return results;
    }
    
    private boolean hasAnalysis(String articleId, AnalysisResult.AnalysisType type) {
        return analysisResultRepository.existsByArticleIdAndAnalysisType(articleId, type);
    }
    
    private AnalysisResult executeAnalysis(NormalizedArticle article, 
                                          AnalysisResult.AnalysisType type, 
                                          String prompt) {
        long startTime = System.currentTimeMillis();
        
        try {
            LlmResponse response = llmClient.chat(SYSTEM_PROMPT_TEMPLATE, prompt);
            
            if (!response.isSuccess()) {
                log.error("分析失败 [{}]: {}", type, response.getErrorMessage());
                return createErrorResult(article, type, response.getErrorMessage());
            }
            
            AnalysisResult result = AnalysisResult.builder()
                .articleId(article.getArticleId())
                .analysisType(type)
                .modelName(response.getModel())
                .inputTokens(response.getInputTokens())
                .outputTokens(response.getOutputTokens())
                .result(response.getContent())
                .confidence(BigDecimal.valueOf(0.85))
                .processingTimeMs((int) (System.currentTimeMillis() - startTime))
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .build();
            
            return analysisResultRepository.save(result);
            
        } catch (Exception e) {
            log.error("分析异常 [{}]: {}", type, e.getMessage(), e);
            return createErrorResult(article, type, e.getMessage());
        }
    }
    
    private AnalysisResult createErrorResult(NormalizedArticle article, 
                                            AnalysisResult.AnalysisType type, 
                                            String error) {
        return AnalysisResult.builder()
            .articleId(article.getArticleId())
            .analysisType(type)
            .result("{\"error\": \"" + error + "\"}")
            .confidence(BigDecimal.ZERO)
            .retryCount(1)
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    // ========== Prompt构建 ==========
    
    private String buildSummaryPrompt(NormalizedArticle article) {
        return String.format("""
            请为以下文章生成摘要分析，输出JSON格式：
            {
                "summary": "300字以内的核心内容摘要",
                "keyPoints": ["要点1", "要点2", "要点3"],
                "readingRecommendation": "阅读建议：必读/推荐/参考"
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 3000));
    }
    
    private String buildClassificationPrompt(NormalizedArticle article) {
        return String.format("""
            请对以下文章进行分类，输出JSON格式：
            {
                "primaryCategory": "主分类（如：平台政策/技术创新/市场动态/行业报告）",
                "secondaryCategories": ["细分标签1", "细分标签2"],
                "tags": ["关键词1", "关键词2", "关键词3"],
                "confidence": 0.92
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 2000));
    }
    
    private String buildSentimentPrompt(NormalizedArticle article) {
        return String.format("""
            请分析以下文章的情感倾向，输出JSON格式：
            {
                "overallSentiment": "positive/neutral/negative",
                "score": 0.65,
                "aspectSentiments": {
                    "行业前景": 0.8,
                    "政策影响": 0.3
                },
                "positivePoints": ["积极因素1", "积极因素2"],
                "negativePoints": ["消极因素1"]
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 2000));
    }
    
    private String buildImpactPrompt(NormalizedArticle article) {
        return String.format("""
            请评估以下文章对广告行业的影响，输出JSON格式：
            {
                "impactLevel": "high/medium/low",
                "affectedAreas": ["影响领域1", "影响领域2"],
                "targetAudience": ["目标人群1", "目标人群2"],
                "urgency": "immediate/short-term/long-term",
                "businessImplication": "商业影响分析（200字）"
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 3000));
    }
    
    private String buildEntityPrompt(NormalizedArticle article) {
        return String.format("""
            请提取以下文章中的关键实体，输出JSON格式：
            {
                "companies": [{"name": "公司名", "type": "公司", "frequency": 3}],
                "products": [{"name": "产品名", "type": "产品", "frequency": 2}],
                "people": [{"name": "人名", "type": "人物", "frequency": 1}],
                "technologies": [{"name": "技术名", "type": "技术", "frequency": 2}],
                "platforms": [{"name": "平台名", "type": "平台", "frequency": 4}]
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 3000));
    }
    
    private String buildTopicPrompt(NormalizedArticle article) {
        return String.format("""
            请提取以下文章的主题，输出JSON格式：
            {
                "mainTopic": "主主题",
                "subTopics": ["子主题1", "子主题2"],
                "industryTrends": ["趋势1", "趋势2"]
            }
            
            文章标题：%s
            文章内容：%s
            """, article.getTitle(), truncateContent(article.getCleanContent(), 2000));
    }
    
    private String truncateContent(String content, int maxLength) {
        if (content == null) return "";
        return content.length() > maxLength ? content.substring(0, maxLength) + "..." : content;
    }
}
