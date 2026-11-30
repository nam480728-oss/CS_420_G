# ===== Stage 1: build bằng Maven =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Tải dependency trước (cache layer: chỉ tải lại khi pom.xml đổi)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
# Test đã chạy ở máy dev (mvnw verify); trong Docker không có MySQL nên bỏ qua
RUN mvn -q -B -DskipTests package && cp target/restaurant-backend-*.jar app.jar

# ===== Stage 2: chạy bằng JRE 17 =====
FROM eclipse-temurin:17-jre
ENV TZ=Asia/Ho_Chi_Minh \
    LANG=C.UTF-8 \
    JAVA_OPTS="-Xmx384m -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
WORKDIR /app

# Không chạy bằng root
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/app.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
