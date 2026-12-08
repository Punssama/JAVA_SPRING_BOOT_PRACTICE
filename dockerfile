# Stage 1: Build file JAR
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Copy file cấu hình Maven trước để tận dụng Docker layer cache
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Copy source code và build (bỏ qua test vì đã chạy test riêng)
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Chạy ứng dụng với JRE gọn nhẹ
FROM eclipse-temurin:25-jre
WORKDIR /app

# Chạy dưới quyền user không phải root để tăng bảo mật
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]