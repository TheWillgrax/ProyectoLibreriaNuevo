# Imagen base de Java 21
FROM eclipse-temurin:21-jdk

# Directorio de trabajo en el contenedor
WORKDIR /app

# Copia todo el proyecto al contenedor (incluye código, pom.xml, mvnw, etc.)
COPY . .

# Da permisos al wrapper de Maven y construye el .jar
RUN chmod +x mvnw && ./mvnw clean package -DskipTests

# Copia el .jar generado y lo renombra
RUN cp target/*.jar app.jar

# Puerto HTTP del servicio
EXPOSE 8080

# Comando para correr Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
