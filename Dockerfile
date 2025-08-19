# ---- Build stage ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# 1) Copy Gradle wrapper & build descriptors first
COPY gradlew gradlew
COPY gradlew.bat gradlew.bat
COPY gradle/ gradle/
COPY settings.gradle* build.gradle* gradle.properties* ./

RUN chmod +x gradlew

# 2) Warm up dependency cache
RUN ./gradlew --no-daemon --stacktrace --info help || true

# 3) Copy the rest
COPY . .

# 4) Build the fat jar
RUN ./gradlew --no-daemon --stacktrace --info clean bootJar -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
