FROM node:24 AS ui
WORKDIR /ui
COPY campushub-frontend/ ./
RUN npm ci && npm run build
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY campushub-backend/ ./
COPY --from=ui /ui/dist/campus-hub-frontend/browser/ src/main/resources/static/
RUN mvn -B -DskipTests package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/target/*.jar app.jar
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-jar", "app.jar", "--spring.profiles.active=public-demo", "--spring.datasource.url=jdbc:h2:mem:campushub_demo;MODE=MySQL;NON_KEYWORDS=DAY,USERS;DB_CLOSE_DELAY=-1", "--spring.datasource.username=sa", "--spring.datasource.password=", "--spring.datasource.driver-class-name=org.h2.Driver", "--spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"]
