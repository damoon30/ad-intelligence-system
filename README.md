# Ad Intelligence System - 广告资讯智能分析系统

一个自动抓取、分析、生成广告行业资讯报告的智能系统。

## 🏗️ 架构设计

采用**DDD分层架构 + 多模块**设计：

```
ad-intelligence-system
├── domain      # 领域层 - 实体定义
├── common      # 公共工具
├── infra       # 基础设施 - DB/Redis/LLM/Repository
├── crawler     # 爬虫层 - 适配器模式支持多平台
├── parser      # 解析层 - 标准化处理
├── process     # 处理层 - 去重/清洗/质量评估
├── analysis    # 分析层 - AI分析服务
├── report      # 报告层 - 生成/推送
├── scheduler   # 调度层 - 定时任务
└── web         # 启动入口 - REST API
```

## 📋 功能特性

### 1. 多平台爬虫
- 巨量引擎 (OceanEngine)
- 阿里妈妈 (Alimama)
- 百度营销
- 腾讯广告
- Google Ads
- Meta Ads

### 2. AI智能分析
- **摘要生成** - 自动提取文章核心观点
- **分类标签** - 智能分类到对应板块
- **情感分析** - 判断文章情感倾向
- **影响评估** - 评估对行业的影响程度
- **实体识别** - 提取公司/产品/人物/技术
- **主题提取** - 归纳文章主题

### 3. 报告生成
- **日报** - 每日早上9点自动生成
- **周报** - 每周一早上10点自动生成
- **自定义报告** - 支持按时间/关键词筛选

### 4. 数据去重
- URL去重
- 内容哈希去重
- 语义去重（待实现）

## 🚀 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

### 配置
编辑 `web/src/main/resources/application.yml`：

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ad_intelligence
    username: root
    password: your_password

# LLM配置（OpenAI）
llm:
  api-key: your-openai-api-key
  model: gpt-4o-mini

# 报告输出路径
report:
  output-path: /app/reports
```

### 数据库初始化
```bash
mysql -u root -p ad_intelligence < scripts/init-db.sql
```

### 构建运行
```bash
# 编译
mvn clean package -DskipTests

# 运行
cd web
cd target
java -jar ad-intelligence-web-1.0.0.jar

# 或本地运行
cd web
mvn spring-boot:run
```

### Docker部署
```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d
```

## 📡 API接口

### 手动触发抓取
```bash
POST /api/reports/crawl
```

### 生成自定义报告
```bash
POST /api/reports/custom?startDate=2026-03-01&endDate=2026-03-09&keyword=AI
```

### 查看报告
```bash
GET /api/reports/{reportId}
```

## ⏰ 定时任务

| 任务 | 时间 | 说明 |
|-----|------|-----|
| dailyCrawl | 每天 8:00 | 抓取各平台最新文章 |
| processArticles | 每 10 分钟 | 处理原始文章，清洗标准化 |
| analyzeArticles | 每 15 分钟 | AI分析文章 |
| generateDailyReport | 每天 9:00 | 生成日报 |
| generateWeeklyReport | 每周一 10:00 | 生成周报 |

## 📁 项目结构

```
.
├── domain/src/main/java/com/adintel/domain/entity/
│   ├── RawArticle.java          # 原始文章
│   ├── NormalizedArticle.java   # 标准化文章
│   ├── AnalysisResult.java      # 分析结果
│   ├── ReportRecord.java        # 报告记录
│   └── SourceConfig.java        # 来源配置
│
├── crawler/src/main/java/com/adintel/crawler/
│   ├── spi/CrawlerAdapter.java              # 爬虫接口
│   ├── adapter/AbstractJsoupCrawler.java    # 爬虫基类
│   ├── adapter/OceanEngineCrawler.java      # 巨量引擎爬虫
│   ├── adapter/AlimamaCrawler.java          # 阿里妈妈爬虫
│   └── manager/CrawlManager.java            # 爬虫管理器
│
├── process/src/main/java/com/adintel/process/
│   └── service/ArticleProcessService.java   # 文章处理服务
│
├── analysis/src/main/java/com/adintel/analysis/
│   ├── service/AiAnalysisService.java       # AI分析接口
│   ├── service/impl/AiAnalysisServiceImpl.java # AI分析实现
│   └── dto/                                 # 分析结果DTO
│
├── report/src/main/java/com/adintel/report/
│   └── service/ReportService.java           # 报告服务
│
├── scheduler/src/main/java/com/adintel/scheduler/
│   └── job/                                 # 定时任务
│
├── infra/src/main/java/com/adintel/infra/
│   ├── repository/                          # JPA仓库
│   └── llm/                                 # LLM客户端
│
└── web/src/main/java/com/adintel/web/
    ├── AdIntelligenceApplication.java       # 启动类
    ├── controller/ReportController.java     # API控制器
    └── resources/application.yml            # 配置文件
```

## 🔧 扩展开发

### 添加新的爬虫源
1. 创建 `XXXCrawler.java` 继承 `AbstractJsoupCrawler`
2. 实现 `getSelectors()` 方法配置CSS选择器
3. 添加 `@Component` 注解自动注册

```java
@Component
public class XXXCrawler extends AbstractJsoupCrawler {
    @Override
    public String getSourceCode() { return "xxx"; }
    
    @Override
    protected CrawlSelectors getSelectors() {
        return CrawlSelectors.builder()
            .listSelector(".article-list li")
            .titleSelector("h3.title")
            .linkSelector("a.read-more")
            .contentSelector(".article-content")
            .build();
    }
}
```

### 自定义AI分析
修改 `AiAnalysisServiceImpl` 中的Prompt模板即可自定义分析维度。

## 📝 注意事项

1. **API限流** - AI分析有API调用频率限制，已添加1秒延迟
2. **Cookie配置** - 部分平台需要配置Cookie才能抓取
3. **内存占用** - 大量文章处理时注意JVM内存配置
4. **数据安全** - 生产环境请修改默认数据库密码

## 📄 License

MIT License
