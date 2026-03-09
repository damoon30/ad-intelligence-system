package com.adintel.process.service.impl;

import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.domain.entity.RawArticle;
import com.adintel.infra.repository.NormalizedArticleRepository;
import com.adintel.infra.repository.RawArticleRepository;
import com.adintel.process.service.ArticleProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章处理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleProcessServiceImpl implements ArticleProcessService {
    
    private final RawArticleRepository rawArticleRepository;
    private final NormalizedArticleRepository normalizedArticleRepository;
    
    @Override
    @Transactional
    public int processPendingArticles(int batchSize) {
        List<RawArticle> pending = rawArticleRepository.findByProcessStatus(RawArticle.ProcessStatus.PENDING);
        
        int processed = 0;
        for (RawArticle raw : pending.stream().limit(batchSize).toList()) {
            try {
                processArticle(raw.getId());
                processed++;
            } catch (Exception e) {
                log.error("处理文章 [{}] 失败: {}", raw.getId(), e.getMessage());
                rawArticleRepository.markError(raw.getId(), RawArticle.ProcessStatus.ERROR, e.getMessage());
            }
        }
        
        return processed;
    }
    
    @Override
    @Transactional
    public void processArticle(Long rawArticleId) {
        RawArticle raw = rawArticleRepository.findById(rawArticleId)
            .orElseThrow(() -> new RuntimeException("文章不存在: " + rawArticleId));
        
        // 标记为处理中
        raw.setProcessStatus(RawArticle.ProcessStatus.PROCESSING);
        rawArticleRepository.save(raw);
        
        try {
            // 检查是否已存在
            if (normalizedArticleRepository.existsByUrlHash(md5(raw.getUrl()))) {
                log.info("文章 [{}] 已存在，跳过", raw.getUrl());
                raw.setProcessStatus(RawArticle.ProcessStatus.DONE);
                rawArticleRepository.save(raw);
                return;
            }
            
            // 内容清洗
            String cleanContent = cleanContent(raw.getRawText());
            String contentHash = md5(cleanContent);
            
            // 检查内容重复
            boolean isDuplicate = normalizedArticleRepository.existsByContentHash(contentHash);
            
            // 计算质量分
            double qualityScore = calculateQualityScore(raw, cleanContent);
            
            // 创建标准化文章
            NormalizedArticle normalized = NormalizedArticle.builder()
                .rawArticleId(raw.getId())
                .articleId(raw.getArticleId())
                .sourceCode(raw.getSourceCode())
                .url(raw.getUrl())
                .title(cleanTitle(raw.getTitle()))
                .cleanContent(cleanContent)
                .summary(cleanContent.length() > 200 ? cleanContent.substring(0, 200) + "..." : cleanContent)
                .contentHash(contentHash)
                .urlHash(md5(raw.getUrl()))
                .publishTime(raw.getPublishTime())
                .normalizedAt(LocalDateTime.now())
                .isDuplicate(isDuplicate)
                .qualityScore(new java.math.BigDecimal(qualityScore))
                .language(raw.getLang())
                .wordCount(cleanContent.split("\\s+").length)
                .readingTimeMinutes(Math.max(1, cleanContent.length() / 500))
                .build();
            
            normalizedArticleRepository.save(normalized);
            
            // 标记原始文章为完成
            raw.setProcessStatus(RawArticle.ProcessStatus.DONE);
            rawArticleRepository.save(raw);
            
            log.info("文章 [{}] 处理完成，质量分: {}", raw.getId(), qualityScore);
            
        } catch (Exception e) {
            log.error("处理文章 [{}] 异常: {}", raw.getId(), e.getMessage());
            raw.setProcessStatus(RawArticle.ProcessStatus.ERROR);
            raw.setLastError(e.getMessage());
            raw.setErrorCount(raw.getErrorCount() + 1);
            rawArticleRepository.save(raw);
            throw e;
        }
    }
    
    @Override
    @Transactional
    public int retryFailedArticles(int maxRetries) {
        List<RawArticle> failed = rawArticleRepository.findRetryableArticles(
            RawArticle.ProcessStatus.ERROR, maxRetries);
        
        int retried = 0;
        for (RawArticle raw : failed) {
            try {
                raw.setProcessStatus(RawArticle.ProcessStatus.PENDING);
                raw.setLastError(null);
                rawArticleRepository.save(raw);
                retried++;
            } catch (Exception e) {
                log.error("重试文章 [{}] 失败: {}", raw.getId(), e.getMessage());
            }
        }
        
        return retried;
    }
    
    // ========== 辅助方法 ==========
    
    private String cleanContent(String rawContent) {
        if (rawContent == null) return "";
        
        // 去除多余空白
        String cleaned = rawContent.replaceAll("\\s+", " ").trim();
        
        // 去除特殊字符
        cleaned = cleaned.replaceAll("[\\x00-\\x08\\x0b\\x0c\\x0e-\\x1f]", "");
        
        return cleaned;
    }
    
    private String cleanTitle(String title) {
        if (title == null) return "无标题";
        return title.trim();
    }
    
    private double calculateQualityScore(RawArticle raw, String cleanContent) {
        double score = 0.5;  // 基础分
        
        // 内容长度
        if (cleanContent.length() > 1000) score += 0.2;
        else if (cleanContent.length() > 500) score += 0.1;
        
        // 有标题
        if (raw.getTitle() != null && !raw.getTitle().isEmpty()) score += 0.1;
        
        // 有发布时间
        if (raw.getPublishTime() != null) score += 0.1;
        
        // 有作者
        if (raw.getAuthor() != null && !raw.getAuthor().isEmpty()) score += 0.1;
        
        return Math.min(1.0, score);
    }
    
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
