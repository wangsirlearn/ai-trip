# AI-Trip 部署指南

## 一、环境要求

### 1.1 基础环境

| 组件 | 版本 | 最低配置 | 说明 |
|------|------|----------|------|
| JDK | 17+ | 2核4G | Java运行环境 |
| Maven | 3.9+ | - | 项目构建 |
| MySQL | 8.0+ | 2核4G | 关系型数据库 |
| Redis | 7.x | 2核2G | 缓存数据库 |
| Elasticsearch | 8.x | 2核4G | 搜索引擎 |

### 1.2 可选组件

| 组件 | 版本 | 说明 |
|------|------|------|
| Nacos | - | 服务注册/配置中心 |
| Sentinel | - | 限流熔断 |
| RabbitMQ | - | 消息队列 |

---

## 二、本地部署

### 2.1 构建项目

```bash
# 1. 克隆项目
git clone <repo-url>
cd ai-trip-java

# 2. 安装公共模块到本地仓库
cd trip-common
mvn clean install -DskipTests

# 3. 返回主目录
cd ..

# 4. 打包所有模块
mvn clean package -DskipTests

# 或跳过测试直接运行
mvn clean install -DskipTests
```

### 2.2 数据库初始化

```bash
# 1. 启动MySQL
# 2. 执行初始化脚本
mysql -u root -p < sql/init.sql
```

### 2.3 配置修改

各模块配置文件位置：`src/main/resources/application.yml`

```yaml
# 通用配置示例
server:
  port: 8080  # 每个模块不同

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/trip
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379

# Elasticsearch配置
elasticsearch:
  host: localhost
  port: 9200

# Nacos配置 (可选)
nacos:
  server-addr: localhost:8848
```

### 2.4 启动顺序

按依赖顺序启动各服务：

```bash
# 1. trip-common (无需启动，公共依赖)
# 2. trip-user (端口 8080)
java -jar trip-user/target/trip-user-1.0.0.jar

# 3. trip-order (端口 8083)
java -jar trip-order/target/trip-order-1.0.0.jar

# 4. trip-hotel (端口 8081)
java -jar trip-hotel/target/trip-hotel-1.0.0.jar

# 5. trip-scenic (端口 8082)
java -jar trip-scenic/target/trip-scenic-1.0.0.jar

# 6. trip-search (端口 8084)
java -jar trip-search/target/trip-search-1.0.0.jar

# 7. trip-chat (端口 8085)
java -jar trip-chat/target/trip-chat-1.0.0.jar

# 8. trip-merchant (端口 8086)
java -jar trip-merchant/target/trip-merchant-1.0.0.jar

# 9. trip-gateway (端口 8089)
java -jar trip-gateway/target/trip-gateway-1.0.0.jar
```

或使用IDE启动：
```
TripUserApplication.java      -> Run as Java Application
TripOrderApplication.java  -> Run as Java Application
...
```

---

## 三、Docker部署

### 3.1 构建镜像

```dockerfile
# Dockerfile 示例
FROM maven:3.9-openjdk-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-slim
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 3.2 Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: trip
    ports:
      - "3306:3306"
    volumes:
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
  
  redis:
    image: redis:7
    ports:
      - "6379:6379"
  
  elasticsearch:
    image: elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"
  
  trip-user:
    build: ./trip-user
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
  
  trip-gateway:
    build: ./trip-gateway
    ports:
      - "8089:8089"
    depends_on:
      - trip-user

networks:
  default:
    driver: bridge
```

```bash
# 启动
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止
docker-compose down
```

---

## 四、K8s部署

### 4.1 Deployment示例

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: trip-user
spec:
  replicas: 2
  selector:
    matchLabels:
      app: trip-user
  template:
    metadata:
      labels:
        app: trip-user
    spec:
      containers:
      - name: trip-user
        image: trip-user:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "k8s"
        - name: MYSQL_HOST
          valueFrom:
            configMapKeyRef:
              name: trip-config
              key: mysql.host
        - name: REDIS_HOST
          valueFrom:
            configMapKeyRef:
              name: trip-config
              key: redis.host
```

### 4.2 Service示例

```yaml
apiVersion: v1
kind: Service
metadata:
  name: trip-user
spec:
  selector:
    app: trip-user
  ports:
  - port: 80
    targetPort: 8080
  type: ClusterIP
```

### 4.3 Ingress示例

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: trip-gateway
spec:
  rules:
  - host: tripp.com
    http:
      paths:
      - path: /api/user
        pathType: Prefix
        backend:
          service:
            name: trip-user
            port:
              number: 80
      - path: /api/hotel
        pathType: Prefix
        backend:
          service:
            name: trip-hotel
            port:
              number: 80
```

---

## 五、环境配置

### 5.1 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| MYSQL_HOST | MySQL地址 | localhost |
| MYSQL_PORT | MySQL端口 | 3306 |
| MYSQL_USER | 用户名 | root |
| MYSQL_PASSWORD | 密码 | - |
| REDIS_HOST | Redis地址 | localhost |
| REDIS_PORT | Redis端口 | 6379 |
| NACOS_SERVER | Nacos地址 | localhost:8848 |
| ES_HOST | Elasticsearch | localhost |
| ES_PORT | ES端口 | 9200 |

### 5.2 生产环境建议

```
┌─────────────────────────────────────────┐
│           生产环境架构                    │
├─────────────────────────────────────────┤
│                                          │
│  ┌─────────────┐     ┌─────────────┐        │
│  │  LB (Nginx)│     │  Gateway  │        │
│  │   (VIP)   │────►│  (K8s)    │        │
│  └─────────────┘     └──────┬──────┘        │
│                            │                │
│     ┌─────────────────────┼──────────────────┐ │
│     │            │       │        │          │ │
│  ┌──▼──┐  ┌───▼──┐  ┌▼────┐  ┌▼───┐ │
│  │User │  │Hotel │  │Order│  │Search│ │
│  │ K8s │  │ K8s │  │ K8s │  │ K8s │ │
│  └──┬──┘  └──┬───┘  └──┬───┘  └──┬───┘ │
│     │        │          │         │       │
│  ┌──▼────────▼──────────▼─────────▼────┐ │
│  │     MySQL Cluster (主从)            │ │
│  └─────────────────────────────────────┘ │
│  ┌──┐  ┌─────┐  ┌───────────┐           │
│  │Redis│  │ ES  │  │ Sentinel │           │
│  │集群│  │集群│  │ Dashboard│           │
│  └──┘  └─────┘  └──────────┘           │
│                                          │
└─────────────────────────────────────────┘
```

---

## 六、运维监控

### 6.1 健康检查

```bash
# 检查服务状态
curl http://localhost:8080/actuator/health

# 检查Gateway
curl http://localhost:8089/actuator/health
```

### 6.2 日志查看

```bash
# 查看实时日志
tail -f logs/app.log

# 查看错误日志
grep ERROR logs/app.log

# 查看最近100行
tail -n 100 logs/app.log
```

### 6.3 性能监控

推荐监控工具：
- Prometheus + Grafana
- SkyWalking
- Pinpoint

---

## 七、常见问题

### 7.1 启动失败

**问题**: 端口被占用
```
Solution: 
  lsof -i :8080
  kill -9 <PID>
```

**问题**: 数据库连接失败
```
Solution: 
  检查MySQL是否启动
  检查application.yml中的数据库配置
```

### 7.2 性能问题

**问题**: 响应慢
```
Solution: 
  1. 检查Redis连接
  2. 检查数据库索引
  3. 查看慢查询日志
```

### 7.3 高并发问题

**问题**: 秒杀库存超卖
```
Solution: 
  1. 使用Redis分布式锁
  2. 使用Lua脚本保证原子性
  3. 开启Sentinel限流
```

---

## 八、安全建议

### 8.1 安全配置

- 修改默认数据库密码
- 配置Redis密码
- 启用HTTPS
- 配置防火墙规则

### 8.2 敏感信息

不要将以下信息提交到代码仓库：
- 密码
- Token
- API密钥
- 数据库连接信息

建议使用环境变量或配置中心管理。

---

*文档版本: v1.0*
*最后更新: 2026-05-03*