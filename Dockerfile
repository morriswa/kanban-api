
FROM amazoncorretto:21-alpine
ENV MAX_HEAP=400
ENV SERVER_PORT=80
COPY app.jar app.jar
ENTRYPOINT exec java -Xmx${MAX_HEAP}M -jar /app.jar
EXPOSE ${SERVER_PORT}
