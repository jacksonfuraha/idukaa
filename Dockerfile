# ── Stage 1: Build the WAR ───────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: Run on Tomcat ───────────────────────────────────────────
FROM tomcat:10.1-jdk17
LABEL maintainer="IDUKA"

# Remove default Tomcat apps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy our WAR as ROOT so it serves at /  (not /IDUKA)
COPY --from=build /app/target/IDUKA.war /usr/local/tomcat/webapps/ROOT.war

# Create upload directory (Railway provides /tmp as writable)
RUN mkdir -p /tmp/iduka_uploads/products \
             /tmp/iduka_uploads/videos \
             /tmp/iduka_uploads/avatars

# Railway injects PORT env variable
ENV PORT=8080
EXPOSE 8080

# Start Tomcat
CMD ["catalina.sh", "run"]
