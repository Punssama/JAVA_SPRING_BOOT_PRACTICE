# syntax=docker/dockerfile:1

# Stage 1: Build file JAR
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Ép Maven dùng IPv4 (tránh nghẽn IPv6 trên WSL2) và tải song song 10 luồng
ENV MAVEN_OPTS="-Djava.net.preferIPv4Stack=true -Dmaven.artifact.threads=10"

# Copy file cấu hình Maven trước để tận dụng Docker layer cache
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Chỉ tải các dependency cần thiết và giữ cache /root/.m2 qua các lần build
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw dependency:resolve -B

# Copy source code và đóng gói file JAR
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw package -DskipTests -B

# Stage 2: Chạy ứng dụng với JRE gọn nhẹ
FROM eclipse-temurin:25-jre
WORKDIR /app

# Tạo user không phải root và cấp quyền thư mục uploads
RUN groupadd -r spring && useradd -r -g spring spring \
    && mkdir -p /app/uploads \
    && chown -R spring:spring /app

USER spring:spring

COPY --from=builder --chown=spring:spring /app/target/*.jar app.jar

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]