# ═══════════════════════════════════════════════════════════════
# Dockerfile — SADU (Java Servlets + Tomcat 9 + Maven)
# Para despliegue en Railway
# ═══════════════════════════════════════════════════════════════

# ── Etapa 1: Compilar con Maven ───────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# ── Etapa 2: Desplegar en Tomcat 9 ────────────────────────────
FROM tomcat:9-jdk17-temurin

# Eliminar la app por defecto de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/ROOT

# Copiar el WAR compilado como ROOT.war (para que sea la app principal)
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

# Puerto que usa Railway (variable PORT o default 8080)
ENV PORT=8080
EXPOSE 8080

# Iniciar Tomcat
CMD ["catalina.sh", "run"]
