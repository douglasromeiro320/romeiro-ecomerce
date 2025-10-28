# Estágio 1: Build da aplicação com Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build

# Define o diretório de trabalho dentro do contêiner
WORKDIR /app

# Copia o pom.xml e baixa as dependências (aproveitando o cache de camadas do Docker)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copia o resto do código-fonte e constrói o .jar
COPY src ./src
RUN mvn package -DskipTests

# Estágio 2: Criação da imagem final com base em uma imagem JRE mínima
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copia o .jar do estágio de build para a imagem final
COPY --from=build /app/target/*.jar app.jar

# Expõe a porta que a aplicação usa
EXPOSE 8080

# Comando para executar a aplicação quando o contêiner iniciar
ENTRYPOINT ["java", "-jar", "app.jar"]