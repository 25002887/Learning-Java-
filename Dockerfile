FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY . .
RUN mkdir -p out && javac -d out backend/exception/*.java backend/model/*.java backend/service/*.java backend/MainServer.java
EXPOSE 8080
CMD ["java", "-cp", "out", "MainServer"]