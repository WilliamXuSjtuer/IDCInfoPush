FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

RUN apk add --no-cache maven

COPY pom.xml .
COPY idc-common/pom.xml idc-common/
COPY idc-system/pom.xml idc-system/
COPY idc-admin/pom.xml idc-admin/
COPY idc-gateway/pom.xml idc-gateway/
COPY idc-agent/pom.xml idc-agent/

RUN mvn dependency:go-offline -pl idc-gateway -am

COPY idc-common/ idc-common/
COPY idc-gateway/ idc-gateway/

RUN mvn clean package -DskipTests -pl idc-gateway -am

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    mkdir -p /app/config /app/logs

COPY --from=builder /app/idc-gateway/target/idc-gateway-1.0.0.jar app.jar

EXPOSE 9000

ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
