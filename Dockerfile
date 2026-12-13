FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY backend/lib/mysql-connector-j-9.7.0.jar /app/lib/mysql-connector-j.jar

COPY backend/src /app/src

COPY frontend /app/frontend

RUN mkdir -p /app/out \
    && find /app/src/main/java -name "*.java" > /app/sources.txt \
    && javac --add-modules jdk.httpserver \
       -cp /app/lib/mysql-connector-j.jar \
       -d /app/out @/app/sources.txt

EXPOSE 10000

CMD ["java", "--add-modules", "jdk.httpserver", "-cp", "out:lib/mysql-connector-j.jar", "com.personalfinance.manager.Main"]