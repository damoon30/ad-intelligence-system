# 多阶段构建
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# 安装Maven
RUN apk add --no-cache maven

# 复制POM和源代码
COPY pom.xml .
COPY domain ./domain
COPY common ./common
COPY infra ./infra
COPY crawler ./crawler
COPY parser ./parser
COPY process ./process
COPY analysis ./analysis
COPY report ./report
COPY scheduler ./scheduler
COPY web ./web

# 构建项目
RUN mvn clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 安装必要工具
RUN apk add --no-cache tzdata curl \
    && ln -snf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo "Asia/Shanghai" > /etc/timezone

# 创建日志和报告目录
RUN mkdir -p /app/logs /app/reports

# 从构建阶段复制JAR
COPY --from=builder /app/web/target/*.jar app.jar

# 复制初始化脚本
COPY scripts/init-db.sql /app/scripts/

EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
