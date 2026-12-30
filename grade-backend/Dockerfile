# ================= 构建阶段：Maven + JDK 17 =================
FROM maven:3-eclipse-temurin-17 AS builder
WORKDIR /build

# 先拷贝 pom，利用 Docker 层缓存加速依赖下载
COPY pom.xml ./
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# ================= 运行阶段：仅 JRE =================
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

ENV TZ=Asia/Shanghai
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
