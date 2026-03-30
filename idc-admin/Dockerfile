FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

RUN apk add --no-cache maven

COPY pom.xml .
COPY idc-common/pom.xml idc-common/
COPY idc-system/pom.xml idc-system/
COPY idc-admin/pom.xml idc-admin/
COPY idc-gateway/pom.xml idc-gateway/
COPY idc-agent/pom.xml idc-agent/

RUN mvn dependency:go-offline -pl idc-admin -am

COPY idc-common/ idc-common/
COPY idc-system/ idc-system/
COPY idc-admin/ idc-admin/

RUN mvn clean package -DskipTests -pl idc-admin -am

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    mkdir -p /app/config /app/logs

COPY --from=builder /app/idc-admin/target/idc-admin-1.0.0-exec.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-jar", "app.jar"]
