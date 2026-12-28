# Etapa 1: construir a aplicação
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY . .

# Executa os testes e gera o JAR
RUN chmod +x mvnw && ./mvnw -B package

# Etapa 2: executar a aplicação
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]