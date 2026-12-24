# syntax=docker/dockerfile:1

# ---- Build ----
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Chép cấu hình Maven trước để tận dụng cache
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B dependency:resolve

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B package -DskipTests

# ---- Run ----
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

# Chạy bằng UID/GID của người dùng Linux để ghi được vào ./uploads.
# Không tạo user mới với số 1000: image nền Ubuntu có thể đã có sẵn user mang số này.
ARG APP_UID=1000
ARG APP_GID=1000
RUN mkdir -p uploads && chown ${APP_UID}:${APP_GID} uploads
USER ${APP_UID}:${APP_GID}

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]
