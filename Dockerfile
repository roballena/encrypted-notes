FROM gradle:8.5-jdk21 AS BUILDER
WORKDIR /app
COPY . .

RUN gradle clean build

FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY --from=BUILDER /app/build/libs/encrypted-notes.jar .
EXPOSE 8080

CMD ["java", "-jar", "encrypted-notes.jar"]