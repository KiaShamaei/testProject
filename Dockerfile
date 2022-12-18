FROM repo.sdb247.com:8084/openj9-17_apm_tzdata:2.0.0
ARG JAR_FILE=web/target/*.jar
COPY ${JAR_FILE} app.jar
EXPOSE 8000
ENTRYPOINT ["java","-jar","/app.jar"]
