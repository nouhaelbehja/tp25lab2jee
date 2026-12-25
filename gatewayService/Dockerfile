# syntax=docker/dockerfile:1
# --- Étape 1 : image "builder", elle compile le projet ---
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Le secret "ca" est facultatif : il sert uniquement derrière un antivirus ou
# un proxy qui intercepte le HTTPS (voir docker-compose.local.yml).
RUN --mount=type=cache,target=/root/.m2 --mount=type=secret,id=ca \
    if [ -s /run/secrets/ca ]; then \
      keytool -importcert -noprompt -cacerts -storepass changeit -alias ca-local -file /run/secrets/ca; \
    fi; \
    mvn -B -q -DskipTests clean package

# --- Étape 2 : image "runtime", elle exécute seulement le JAR ---
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar gateway-service.jar
EXPOSE 8888
ENTRYPOINT ["java","-jar","/app/gateway-service.jar"]
