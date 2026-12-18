# Build em uma etapa, execução em outra: a imagem final não leva Maven nem código-fonte.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/target/consulta-ac-ar-*.jar app.jar
COPY --chmod=755 docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
# Nunca rodar como root dentro do contêiner.
USER app
EXPOSE 8080
ENTRYPOINT ["docker-entrypoint.sh"]
