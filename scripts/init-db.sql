-- 广告行业动态自动分析系统数据库表结构
-- 支持 MySQL 8.0+ / PostgreSQL 14+
-- 创建数据库: CREATE DATABASE ad_intelligence DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ============================================
-- 1. 数据源配置表
-- ============================================
CREATE TABLE IF NOT EXISTS source_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_code VARCHAR(64) NOT NULL COMMENT '来源编码(唯一)',
    source_name VARCHAR(128) NOT NULL COMMENT '来源名称',
    source_type VARCHAR(32) NOT NULL COMMENT '来源类型: OFFICIAL/NEWS/SOCIAL/DOCUMENT',
    company_name VARCHAR(64) COMMENT '所属公司',
    base_url VARCHAR(512) NOT NULL COMMENT '基础URL',
    entry_urls JSON COMMENT '入口URL列表',
    crawl_config JSON COMMENT '抓取配置(JSON)',
    headers JSON COMMENT '请求头配置',
    cookies TEXT COMMENT 'Cookie字符串',
    crawl_interval_minutes INT DEFAULT 60 COMMENT '抓取间隔(分钟)',
    priority INT DEFAULT 5 COMMENT '优先级(1-10)',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    last_crawl_time TIMESTAMP NULL COMMENT '最后抓取时间',
    next_crawl_time TIMESTAMP NULL COMMENT '下次抓取时间',
    success_count INT DEFAULT 0 COMMENT '成功次数',
    fail_count INT DEFAULT 0 COMMENT '失败次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_source_code (source_code),
    INDEX idx_source_type (source_type),
    INDEX idx_enabled (enabled),
    INDEX idx_next_crawl (next_crawl_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据源配置表';

-- ============================================
-- 2. 抓取任务表
-- ============================================
CREATE TABLE IF NOT EXISTS crawl_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id VARCHAR(64) NOT NULL COMMENT '任务唯一标识',
    source_code VARCHAR(64) NOT NULL COMMENT '来源编码',
    task_type VARCHAR(32) NOT NULL COMMENT '任务类型: FULL/INCREMENTAL/RETRY',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/RUNNING/SUCCESS/FAIL/CANCEL',
    priority INT DEFAULT 5 COMMENT '优先级',
    start_url VARCHAR(512) COMMENT '起始URL',
    total_pages INT DEFAULT 0 COMMENT '总页数',
    total_items INT DEFAULT 0 COMMENT '总条目数',
    success_items INT DEFAULT 0 COMMENT '成功条目数',
    fail_items INT DEFAULT 0 COMMENT '失败条目数',
    error_message TEXT COMMENT '错误信息',
    started_at TIMESTAMP NULL COMMENT '开始时间',
    completed_at TIMESTAMP NULL COMMENT '完成时间',
    duration_ms INT DEFAULT 0 COMMENT '执行时长(毫秒)',
    trace_id VARCHAR(64) COMMENT '追踪ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_task_id (task_id),
    INDEX idx_source_code (source_code),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_trace_id (trace_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='抓取任务表';

-- ============================================
-- 3. 原始文章表
-- ============================================
CREATE TABLE IF NOT EXISTS raw_article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    article_id VARCHAR(128) NOT NULL COMMENT '文章唯一标识(URL的hash)',
    task_id VARCHAR(64) NOT NULL COMMENT '所属任务ID',
    source_code VARCHAR(64) NOT NULL COMMENT '来源编码',
    url VARCHAR(2048) NOT NULL COMMENT '文章URL',
    title VARCHAR(512) COMMENT '文章标题',
    raw_content LONGTEXT COMMENT '原始内容(HTML)',
    raw_text LONGTEXT COMMENT '提取的原始文本',
    publish_time TIMESTAMP NULL COMMENT '发布时间',
    author VARCHAR(128) COMMENT '作者',
    lang VARCHAR(16) DEFAULT 'zh' COMMENT '语言',
    content_type VARCHAR(32) DEFAULT 'HTML' COMMENT '内容类型: HTML/JSON/XML',
    http_status INT DEFAULT 200 COMMENT 'HTTP状态码',
    content_length INT DEFAULT 0 COMMENT '内容长度(字节)',
    crawl_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '抓取时间',
    process_status VARCHAR(32) DEFAULT 'PENDING' COMMENT '处理状态: PENDING/PROCESSING/DONE/ERROR',
    error_count INT DEFAULT 0 COMMENT '错误次数',
    last_error TEXT COMMENT '最后错误信息',
    metadata JSON COMMENT '元数据(JSON)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_article_id (article_id),
    INDEX idx_task_id (task_id),
    INDEX idx_source_code (source_code),
    INDEX idx_process_status (process_status),
    INDEX idx_publish_time (publish_time),
    INDEX idx_crawl_time (crawl_time),
    FULLTEXT INDEX ft_title_content (title, raw_text)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='原始文章表';

-- ============================================
-- 4. 标准化文章表
-- ============================================
CREATE TABLE IF NOT EXISTS normalized_article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    raw_article_id BIGINT NOT NULL COMMENT '原始文章ID',
    article_id VARCHAR(128) NOT NULL COMMENT '文章唯一标识',
    source_code VARCHAR(64) NOT NULL COMMENT '来源编码',
    url VARCHAR(2048) NOT NULL COMMENT '文章URL',
    title VARCHAR(512) NOT NULL COMMENT '清洗后的标题',
    clean_content LONGTEXT COMMENT '清洗后的正文内容',
    summary TEXT COMMENT '文章摘要',
    keywords JSON COMMENT '关键词列表',
    entities JSON COMMENT '命名实体(公司/产品/人名等)',
    content_hash VARCHAR(64) NOT NULL COMMENT '内容SimHash',
    url_hash VARCHAR(64) NOT NULL COMMENT 'URL MD5',
    semantic_hash VARCHAR(64) COMMENT '语义向量Hash',
    publish_time TIMESTAMP NULL COMMENT '发布时间',
    normalized_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '标准化时间',
    is_duplicate TINYINT(1) DEFAULT 0 COMMENT '是否重复',
    duplicate_of VARCHAR(128) COMMENT '重复于哪篇文章',
    quality_score DECIMAL(3,2) DEFAULT 0.00 COMMENT '质量评分(0-1)',
    language VARCHAR(16) DEFAULT 'zh' COMMENT '检测语言',
    word_count INT DEFAULT 0 COMMENT '字数统计',
    reading_time_minutes INT DEFAULT 0 COMMENT '阅读时长(分钟)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_article_id (article_id),
    INDEX idx_raw_article_id (raw_article_id),
    INDEX idx_source_code (source_code),
    INDEX idx_content_hash (content_hash),
    INDEX idx_url_hash (url_hash),
    INDEX idx_semantic_hash (semantic_hash),
    INDEX idx_is_duplicate (is_duplicate),
    INDEX idx_publish_time (publish_time),
    FULLTEXT INDEX ft_title_content (title, clean_content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标准化文章表';

-- ============================================
-- 5. 主题事件表
-- ============================================
CREATE TABLE IF NOT EXISTS topic_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    event_id VARCHAR(128) NOT NULL COMMENT '事件唯一标识',
    event_title VARCHAR(512) NOT NULL COMMENT '事件标题',
    event_summary TEXT COMMENT '事件摘要',
    event_type VARCHAR(64) COMMENT '事件类型: PRODUCT_UPDATE/POLICY_CHANGE/INDUSTRY_NEWS',
    company VARCHAR(64) COMMENT '相关公司',
    products JSON COMMENT '相关产品',
    importance INT DEFAULT 3 COMMENT '重要程度(1-5)',
    sentiment VARCHAR(16) COMMENT '情绪: POSITIVE/NEGATIVE/NEUTRAL',
    sentiment_score DECIMAL(3,2) COMMENT '情绪分数(-1到1)',
    impact_analysis TEXT COMMENT '影响分析',
    start_time TIMESTAMP NULL COMMENT '事件开始时间',
    end_time TIMESTAMP NULL COMMENT '事件结束时间',
    article_count INT DEFAULT 0 COMMENT '关联文章数',
    status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/CLOSED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_event_id (event_id),
    INDEX idx_company (company),
    INDEX idx_event_type (event_type),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time),
    INDEX idx_sentiment (sentiment)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='主题事件表';

-- ============================================
-- 6. 文章事件关联表
-- ============================================
CREATE TABLE IF NOT EXISTS article_topic_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    article_id VARCHAR(128) NOT NULL COMMENT '文章ID',
    event_id VARCHAR(128) NOT NULL COMMENT '事件ID',
    relevance_score DECIMAL(3,2) DEFAULT 0.00 COMMENT '关联分数(0-1)',
    is_main_article TINYINT(1) DEFAULT 0 COMMENT '是否为主要文章',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_article_event (article_id, event_id),
    INDEX idx_event_id (event_id),
    INDEX idx_relevance (relevance_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章事件关联表';

-- ============================================
-- 7. 分析结果表
-- ============================================
CREATE TABLE IF NOT EXISTS analysis_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    article_id VARCHAR(128) NOT NULL COMMENT '文章ID',
    analysis_type VARCHAR(64) NOT NULL COMMENT '分析类型: SUMMARY/CLASSIFICATION/SENTIMENT/IMPACT',
    model_name VARCHAR(64) COMMENT '使用的模型',
    input_tokens INT DEFAULT 0 COMMENT '输入token数',
    output_tokens INT DEFAULT 0 COMMENT '输出token数',
    result JSON NOT NULL COMMENT '分析结果(JSON)',
    confidence DECIMAL(3,2) DEFAULT 0.00 COMMENT '置信度',
    processing_time_ms INT DEFAULT 0 COMMENT '处理时间(毫秒)',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_article_type (article_id, analysis_type),
    INDEX idx_analysis_type (analysis_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分析结果表';

-- ============================================
-- 8. 报告记录表
-- ============================================
CREATE TABLE IF NOT EXISTS report_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    report_id VARCHAR(128) NOT NULL COMMENT '报告唯一标识',
    report_type VARCHAR(32) NOT NULL COMMENT '报告类型: DAILY/WEEKLY/SPECIAL',
    report_title VARCHAR(512) NOT NULL COMMENT '报告标题',
    report_date DATE NOT NULL COMMENT '报告日期',
    start_date DATE NOT NULL COMMENT '统计开始日期',
    end_date DATE NOT NULL COMMENT '统计结束日期',
    total_articles INT DEFAULT 0 COMMENT '文章总数',
    total_events INT DEFAULT 0 COMMENT '事件总数',
    summary TEXT COMMENT '报告摘要',
    content LONGTEXT COMMENT '报告正文(Markdown)',
    highlights JSON COMMENT ' highlights(JSON数组)',
    key_events JSON COMMENT '关键事件',
    sentiment_distribution JSON COMMENT '情绪分布',
    company_mentions JSON COMMENT '公司提及统计',
    file_path VARCHAR(512) COMMENT '文件存储路径',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    status VARCHAR(32) DEFAULT 'GENERATING' COMMENT '状态: GENERATING/COMPLETED/FAIL',
    generated_at TIMESTAMP NULL COMMENT '生成时间',
    send_status VARCHAR(32) DEFAULT 'PENDING' COMMENT '发送状态: PENDING/SENT/FAIL',
    sent_at TIMESTAMP NULL COMMENT '发送时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_report_id (report_id),
    INDEX idx_report_type (report_type),
    INDEX idx_report_date (report_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报告记录表';

-- ============================================
-- 9. 任务日志表
-- ============================================
CREATE TABLE IF NOT EXISTS task_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    trace_id VARCHAR(64) NOT NULL COMMENT '追踪ID',
    task_type VARCHAR(32) NOT NULL COMMENT '任务类型: CRAWL/PARSE/ANALYZE/REPORT',
    task_id VARCHAR(64) COMMENT '任务ID',
    source_code VARCHAR(64) COMMENT '来源编码',
    log_level VARCHAR(16) NOT NULL DEFAULT 'INFO' COMMENT '日志级别: DEBUG/INFO/WARN/ERROR',
    log_message TEXT NOT NULL COMMENT '日志内容',
    context JSON COMMENT '上下文信息',
    exception_stack TEXT COMMENT '异常堆栈',
    host_name VARCHAR(64) COMMENT '主机名',
    thread_name VARCHAR(64) COMMENT '线程名',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_task_id (task_id),
    INDEX idx_task_type (task_type),
    INDEX idx_log_level (log_level),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务日志表';

-- ============================================
-- 插入示例数据源配置
-- ============================================
INSERT INTO source_config (source_code, source_name, source_type, company_name, base_url, crawl_config, crawl_interval_minutes, priority) VALUES
('google-ads-blog', 'Google Ads Blog', 'OFFICIAL', 'Google', 'https://blog.google/products/ads/', '{"listSelector": "article", "titleSelector": "h2", "linkSelector": "a", "contentSelector": ".content", "pagination": false}', 360, 10),
('meta-ads-news', 'Meta Ads News', 'OFFICIAL', 'Meta', 'https://www.facebook.com/business/news', '{"listSelector": ".news-item", "titleSelector": "h3", "linkSelector": "a", "usePlaywright": true}', 360, 10),
('tiktok-business', 'TikTok for Business', 'OFFICIAL', 'ByteDance', 'https://www.tiktok.com/business/en-US/blog', '{"listSelector": "article", "titleSelector": "h2", "pagination": true}', 480, 9),
('amazon-ads-blog', 'Amazon Ads Blog', 'OFFICIAL', 'Amazon', 'https://advertising.amazon.com/blog', '{"listSelector": ".blog-post", "titleSelector": "h2", "linkSelector": "a"}', 720, 8),
('microsoft-ads-blog', 'Microsoft Advertising Blog', 'OFFICIAL', 'Microsoft', 'https://about.ads.microsoft.com/blog', '{"listSelector": "article", "titleSelector": "h2"}', 720, 8),
('apple-search-ads', 'Apple Search Ads', 'OFFICIAL', 'Apple', 'https://searchads.apple.com/news/', '{"listSelector": ".news-item", "titleSelector": "h3"}', 1440, 7),
('oceanengine', '巨量引擎', 'OFFICIAL', 'ByteDance', 'https://www.oceanengine.com/news', '{"listSelector": ".news-item", "titleSelector": "h3", "lang": "zh"}', 360, 10),
('tencent-ads', '腾讯广告', 'OFFICIAL', 'Tencent', 'https://e.qq.com/news/', '{"listSelector": ".news-list li", "titleSelector": "a", "lang": "zh"}', 360, 10),
('baidu-marketing', '百度营销', 'OFFICIAL', 'Baidu', 'https://yingxiao.baidu.com/news.html', '{"listSelector": ".news-item", "titleSelector": "h4", "lang": "zh"}', 480, 9),
('alimama', '阿里妈妈', 'OFFICIAL', 'Alibaba', 'https://www.alimama.com/news.htm', '{"listSelector": ".news-list li", "titleSelector": "a", "lang": "zh"}', 480, 9)
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;
