# Usar una imagen base de Java (JDK 21)
FROM eclipse-temurin:21-jdk-alpine

# Directorio de trabajo
WORKDIR /app

# Copiar el código fuente y el pom.xml
COPY . .

# Compilar el proyecto (usando wrapper si existe, o javac directo si no hay maven)
# Aquí asumimos que compilamos manualmente o usamos javac
RUN javac -d out src/main/java/org/example/*.java

# Exponer el puerto (aunque Railway lo asigna dinámicamente, es buena práctica documentarlo)
EXPOSE 12345

# Comando para ejecutar el servidor
CMD ["java", "-cp", "out", "org.example.Server"]
