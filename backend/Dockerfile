# ============ 阶段一：Maven 构建 ============
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 先拷贝 pom.xml 单独拉取依赖，充分利用 Docker 层缓存
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

# 再拷贝源码并打包（跳过测试以加快镜像构建）
COPY src ./src
RUN mvn -B -q -DskipTests package

# ============ 阶段二：运行时镜像 ============
FROM eclipse-temurin:17-jre
WORKDIR /app

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m"

COPY --from=build /build/target/grade-management.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]