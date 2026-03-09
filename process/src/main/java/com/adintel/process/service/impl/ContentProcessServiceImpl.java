package com.adintel.process.service.impl;

import com.adintel.domain.entity.NormalizedArticle;
import com.adintel.domain.entity.RawArticle;
import com.adintel.infra.repository.NormalizedArticleRepository;
import com.adintel.process.service.ContentProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 内容处理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentProcessServiceImpl implements ContentProcessService {
    
    private final NormalizedArticleRepository normalizedArticleRepository;
    
    // 停用词
    private static final Set<String> STOP_WORDS = Set.of(
        "的", "了", "在", "是", "我", "有", "和", "就", "不", "人", "都", "一", "一个", "上", "也", "很", "到", "说", "要", "去", "你", "会", "着", "没有", "看", "好", "自己", "这", "那"
    );
    
    @Override
    @Transactional
    public NormalizedArticle process(RawArticle rawArticle) {
        log.info("处理文章: {}", rawArticle.getUrl());
        
        // 检查是否已存在
        Optional<NormalizedArticle> existing = normalizedArticleRepository.findByRawArticleId(rawArticle.getId());
        if (existing.isPresent()) {
            log.info("文章已处理过，跳过: {}", rawArticle.getArticleId());
            return existing.get();
        }
        
        // 提取正文
        String cleanContent = extractMainContent(rawArticle.getRawText());
        
        // 计算哈希
        String contentHash = sha256(cleanContent);
        String urlHash = sha256(rawArticle.getUrl());
        
        // 检查重复
        boolean isDuplicate = normalizedArticleRepository.existsByContentHash(contentHash);
        String duplicateOf = null;
        if (isDuplicate) {
            Optional<NormalizedArticle> dup = normalizedArticleRepository.findByContentHash(contentHash);
            duplicateOf = dup.map(NormalizedArticle::getArticleId).orElse(null);
            log.info("发现重复文章: {} -> {}", rawArticle.getArticleId(), duplicateOf);
        }
        
        // 生成摘要
        String summary = generateSummary(cleanContent, 200);
        
        // 提取关键词
        List<String> keywords = extractKeywords(cleanContent, 10);
        
        // 计算质量分
        double qualityScore = calculateQualityScore(cleanContent);
        
        // 计算阅读时间
        int readingTime = estimateReadingTime(cleanContent);
        
        // 构建实体
        NormalizedArticle normalized = NormalizedArticle.builder()
            .rawArticleId(rawArticle.getId())
            .articleId(rawArticle.getArticleId())
            .sourceCode(rawArticle.getSourceCode())
            .url(rawArticle.getUrl())
            .title(cleanTitle(rawArticle.getTitle()))
            .cleanContent(cleanContent)
            .summary(summary)
            .keywords(toJson(keywords))
            .entities("{}")  // 由AI分析填充
            .contentHash(contentHash)
            .urlHash(urlHash)
            .publishTime(rawArticle.getPublishTime())
            .normalizedAt(LocalDateTime.now())
            .isDuplicate(isDuplicate)
            .duplicateOf(duplicateOf)
            .qualityScore(BigDecimal.valueOf(qualityScore))
            .language(detectLanguage(cleanContent))
            .wordCount(cleanContent.length())
            .readingTimeMinutes(readingTime)
            .createdAt(LocalDateTime.now())
            .build();
        
        return normalizedArticleRepository.save(normalized);
    }
    
    @Override
    @Transactional
    public List<NormalizedArticle> processBatch(List<RawArticle> rawArticles) {
        List<NormalizedArticle> results = new ArrayList<>();
        for (RawArticle raw : rawArticles) {
            try {
                NormalizedArticle normalized = process(raw);
                results.add(normalized);
            } catch (Exception e) {
                log.error("处理文章失败 [{}]: {}", raw.getArticleId(), e.getMessage());
            }
        }
        return results;
    }
    
    @Override
    public boolean isDuplicate(String contentHash) {
        return normalizedArticleRepository.existsByContentHash(contentHash);
    }
    
    @Override
    public double calculateQualityScore(String content) {
        if (content == null || content.isEmpty()) {
            return 0.0;
        }
        
        double score = 0.5;  // 基础分
        
        // 长度评分
        int length = content.length();
        if (length > 2000) score += 0.15;
        else if (length > 1000) score += 0.1;
        else if (length > 500) score += 0.05;
        
        // 结构评分（有段落、有标点）
        if (content.contains("\n\n")) score += 0.1;
        if (content.split("。").length > 5) score += 0.1;
        
        // 信息密度（去除停用词后的有效词汇比例）
        Set<String> words = tokenize(content);
        long validWords = words.stream().filter(w -> !STOP_WORDS.contains(w)).count();
        double density = words.isEmpty() ? 0 : (double) validWords / words.size();
        score += density * 0.15;
        
        return Math.min(1.0, score);
    }
    
    @Override
    public List<String> extractKeywords(String content, int topN) {
        if (content == null || content.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 简单的TF统计
        Map<String, Integer> wordFreq = new HashMap<>();
        Set<String> words = tokenize(content);
        
        for (String word : words) {
            if (word.length() >= 2 && !STOP_WORDS.contains(word)) {
                wordFreq.merge(word, 1, Integer::sum);
            }
        }
        
        return wordFreq.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(topN)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    @Override
    public int estimateReadingTime(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        // 假设阅读速度 400字/分钟
        return Math.max(1, content.length() / 400);
    }
    
    // ========== 私有方法 ==========
    
    private String extractMainContent(String rawText) {
        if (rawText == null) return "";
        
        // 清理HTML标签
        String text = rawText.replaceAll("\u003c[^\u003e]+\u003e", " ");
        
        // 清理空白字符
        text = text.replaceAll("\\s+", " ").trim();
        
        // 清理特殊字符
        text = text.replaceAll("[\\n\\r\\t]+", "\n");
        
        return text;
    }
    
    private String cleanTitle(String title) {
        if (title == null) return "";
        return title.trim()
            .replaceAll("\\s+", " ")
            .replaceAll("^【[^】]*】", "")
            .replaceAll("【[^】]*】$", "");
    }
    
    private String generateSummary(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        
        // 简单摘要：取前N个字符，在句号处截断
        String truncated = content.substring(0, maxLength);
        int lastPeriod = truncated.lastIndexOf("。");
        if (lastPeriod > maxLength * 0.7) {
            return truncated.substring(0, lastPeriod + 1);
        }
        return truncated + "...";
    }
    
    private Set<String> tokenize(String content) {
        Set<String> words = new HashSet<>();
        
        // 匹配中文字符
        Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fa5]{2,}");
        Matcher matcher = chinesePattern.matcher(content);
        while (matcher.find()) {
            words.add(matcher.group());
        }
        
        // 匹配英文单词
        Pattern englishPattern = Pattern.compile("[a-zA-Z]{3,}");
        Matcher engMatcher = englishPattern.matcher(content);
        while (engMatcher.find()) {
            words.add(engMatcher.group().toLowerCase());
        }
        
        return words;
    }
    
    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
    
    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append("\"").append(list.get(i).replace("\"", "\\\"")).append("\"");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String detectLanguage(String content) {
        if (content == null || content.isEmpty()) return "zh";
        
        int chineseCount = 0;
        int englishCount = 0;
        
        for (char c : content.toCharArray()) {
            if (c >= 0x4e00 && c <= 0x9fa5) chineseCount++;
            else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) englishCount++;
        }
        
        return chineseCount > englishCount ? "zh" : "en";
    }
}
