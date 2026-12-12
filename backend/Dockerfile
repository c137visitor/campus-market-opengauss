# 运行镜像: 基于 Eclipse Temurin JRE 17
# 采用"预编译 jar"封装方式: 构建产物由宿主机 Maven 生成 (mvn package -DskipTests),
# 镜像只负责运行, 避免构建阶段拉取大型 Maven 基础镜像。
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/campus-market-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
