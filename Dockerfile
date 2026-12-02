FROM node:22-alpine AS web
WORKDIR /web
COPY system-shop-web/package*.json ./
RUN npm ci
COPY system-shop-web/ ./
RUN npm run build

FROM eclipse-temurin:17-jdk AS api
WORKDIR /api
COPY system-shop/.mvn .mvn
COPY system-shop/mvnw system-shop/pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY system-shop/src src
COPY --from=web /web/dist src/main/resources/static
RUN ./mvnw -q -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S loja && adduser -S loja -G loja
USER loja
WORKDIR /app
COPY --from=api /api/target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-Xss512k", "-jar", "app.jar"]
