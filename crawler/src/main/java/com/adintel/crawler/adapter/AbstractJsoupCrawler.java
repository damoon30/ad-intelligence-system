package com.adintel.crawler.adapter;

import com.adintel.crawler.spi.CrawlerAdapter;
import com.adintel.domain.entity.RawArticle;
import com.adintel.domain.entity.SourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于Jsoup的爬虫适配器基类
 */
@Slf4j
public abstract class AbstractJsoupCrawler implements CrawlerAdapter {
    
    protected static final int DEFAULT_TIMEOUT = 30000;
    protected static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.0";
    
    /**
     * 获取选择器配置
     */
    protected abstract CrawlSelectors getSelectors();
    
    /**
     * 解析文章列表页
     */
    @Override
    public List<RawArticle> crawlList(SourceConfig config, String taskId) {
        List<RawArticle> articles = new ArrayList<>();
        CrawlSelectors selectors = getSelectors();
        
        try {
            String baseUrl = config.getBaseUrl();
            Document doc = fetchDocument(baseUrl, config);
            
            if (doc == null) {
                log.error("无法获取页面: {}", baseUrl);
                return articles;
            }
            
            Elements items = doc.select(selectors.getListSelector());
            log.info("[{}] 找到 {} 篇文章", getSourceCode(), items.size());
            
            for (Element item : items) {
                try {
                    RawArticle article = parseListItem(item, config, taskId, selectors);
                    if (article != null) {
                        articles.add(article);
                    }
                } catch (Exception e) {
                    log.warn("解析文章项失败: {}", e.getMessage());
                }
            }
            
        } catch (Exception e) {
            log.error("抓取列表失败: {}", e.getMessage(), e);
        }
        
        return articles;
    }
    
    /**
     * 抓取文章详情
     */
    @Override
    public RawArticle crawlDetail(RawArticle article, SourceConfig config) {
        try {
            Document doc = fetchDocument(article.getUrl(), config);
            if (doc == null) {
                return article;
            }
            
            CrawlSelectors selectors = getSelectors();
            
            // 提取标题
            if (selectors.getTitleSelector() != null) {
                Element titleElem = doc.selectFirst(selectors.getTitleSelector());
                if (titleElem != null) {
                    article.setTitle(titleElem.text().trim());
                }
            }
            
            // 提取内容
            if (selectors.getContentSelector() != null) {
                Elements contentElems = doc.select(selectors.getContentSelector());
                if (!contentElems.isEmpty()) {
                    String html = contentElems.html();
                    String text = contentElems.text().trim();
                    article.setRawContent(html);
                    article.setRawText(text);
                }
            }
            
            // 提取发布时间
            if (selectors.getTimeSelector() != null) {
                Element timeElem = doc.selectFirst(selectors.getTimeSelector());
                if (timeElem != null) {
                    LocalDateTime publishTime = parseTime(timeElem.text().trim());
                    article.setPublishTime(publishTime);
                }
            }
            
            // 提取作者
            if (selectors.getAuthorSelector() != null) {
                Element authorElem = doc.selectFirst(selectors.getAuthorSelector());
                if (authorElem != null) {
                    article.setAuthor(authorElem.text().trim());
                }
            }
            
            article.setCrawlTime(LocalDateTime.now());
            
        } catch (Exception e) {
            log.error("抓取详情失败 [{}]: {}", article.getUrl(), e.getMessage());
        }
        
        return article;
    }
    
    /**
     * 解析列表项
     */
    protected RawArticle parseListItem(Element item, SourceConfig config, 
                                      String taskId, CrawlSelectors selectors) {
        try {
            // 提取链接
            Element linkElem = item.selectFirst(selectors.getLinkSelector());
            if (linkElem == null) {
                return null;
            }
            
            String href = linkElem.attr("href");
            String fullUrl = resolveUrl(config.getBaseUrl(), href);
            
            // 生成文章ID (URL的MD5)
            String articleId = md5(fullUrl);
            
            // 提取标题
            String title = "";
            if (selectors.getTitleSelector() != null) {
                Element titleElem = item.selectFirst(selectors.getTitleSelector());
                if (titleElem != null) {
                    title = titleElem.text().trim();
                }
            }
            
            return RawArticle.builder()
                .articleId(articleId)
                .taskId(taskId)
                .sourceCode(config.getSourceCode())
                .url(fullUrl)
                .title(title)
                .lang(config.getSourceCode().contains("google") || config.getSourceCode().contains("meta") ? "en" : "zh")
                .processStatus(RawArticle.ProcessStatus.PENDING)
                .build();
                
        } catch (Exception e) {
            log.warn("解析列表项失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 获取页面文档
     */
    protected Document fetchDocument(String url, SourceConfig config) {
        try {
            return Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .timeout(DEFAULT_TIMEOUT)
                .followRedirects(true)
                .get();
        } catch (IOException e) {
            log.error("获取页面失败 [{}]: {}", url, e.getMessage());
            return null;
        }
    }
    
    /**
     * 解析相对URL
     */
    protected String resolveUrl(String baseUrl, String href) {
        if (href == null || href.isEmpty()) {
            return baseUrl;
        }
        if (href.startsWith("http://") || href.startsWith("https://")) {
            return href;
        }
        try {
            URL base = new URL(baseUrl);
            return new URL(base, href).toString();
        } catch (MalformedURLException e) {
            return baseUrl + href;
        }
    }
    
    /**
     * 解析时间字符串
     */
    protected LocalDateTime parseTime(String timeStr) {
        // TODO: 实现时间解析逻辑
        return LocalDateTime.now();
    }
    
    /**
     * 计算MD5
     */
    protected String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
    
    @Override
    public boolean testConnection(SourceConfig config) {
        try {
            Document doc = fetchDocument(config.getBaseUrl(), config);
            return doc != null;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 选择器配置
     */
    @lombok.Data
    @lombok.Builder
    public static class CrawlSelectors {
        private String listSelector;      // 列表项选择器
        private String titleSelector;     // 标题选择器
        private String linkSelector;      // 链接选择器
        private String contentSelector;   // 内容选择器
        private String timeSelector;      // 时间选择器
        private String authorSelector;    // 作者选择器
    }
}
