# syntax=docker/dockerfile:1

# Note: This uses Amazon Corretto instead of Eclipse Temurin
FROM public.ecr.aws/docker/library/maven:3.9.6-amazoncorretto-11 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package

FROM public.ecr.aws/amazoncorretto/amazoncorretto:11
ENV SECRET_NAME=my-secret \
    SECRET_NAMESPACE=default
WORKDIR /app
COPY --from=build /workspace/target/kube-secret-poc-0.1.0-SNAPSHOT.jar /app/kube-secret-poc.jar
ENTRYPOINT ["java","-jar","/app/kube-secret-poc.jar","--kubernetes.mode=incluster"]
