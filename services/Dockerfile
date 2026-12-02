# syntax=docker/dockerfile:1
# One Dockerfile for every Java microservice. Build context: services/
#   docker build --build-arg SERVICE=provider-service -t kaamkaaj/provider-service services/
FROM maven:3.9-eclipse-temurin-25 AS build
ARG SERVICE
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -pl ${SERVICE} -am -DskipTests package \
 && java -Djarmode=tools -jar ${SERVICE}/target/app.jar extract --layers --launcher --destination /extracted

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /extracted/dependencies/ ./
COPY --from=build /extracted/spring-boot-loader/ ./
COPY --from=build /extracted/snapshot-dependencies/ ./
COPY --from=build /extracted/application/ ./
USER 10001
EXPOSE 8080
# Runtime config is NOT baked in: mounted at /etc/kaamkaaj/application.yml (ConfigMap).
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
