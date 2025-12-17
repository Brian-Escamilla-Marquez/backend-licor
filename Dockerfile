FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
# Esto busca el archivo .jar que genera Maven y lo renombra a app.jar
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
