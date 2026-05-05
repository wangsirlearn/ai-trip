# AI旅行平台 (AI-Trip) 项目文档

## 项目概述

### 项目简介
综合性在线旅游预订平台，支持酒店民宿预订、景点门票购买、机票查询、旅游攻略等功能，并提供AI智能客服7×24小时服务。

### 对标产品
- 携程 (Ctrip)
- 美团酒旅
- 去哪儿
- 飞猪

### 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | SpringBoot 3.2.0 |
| 微服务 | SpringCloud 2023.0.0 |
| 微服务组件 | Spring Cloud Alibaba 2023.0.1.0 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7.x |
| 搜索引擎 | Elasticsearch 8.x |
| 服务注册/配置 | Nacos |
| 限流熔断 | Sentinel |
| 服务调用 | OpenFeign 4.1.0 |
| ORM | MyBatis-Plus 3.5.5 |
| 安全 | JWT 0.12.3 |
| AI客服 | LLM API (待接入) |
| 构建 | Maven 3.9+ |
| Java版本 | JDK 17 |

---

## 模块架构

### 模块划分

```
ai-trip-java/
├── pom.xml                       # 父项目
├── trip-common/                 # 公共模块(工具类、常量、异常、结果封装)
├── trip-gateway/               # API网关(路由转发、限流熔断)
├── trip-user/                   # 用户模块(登录注册、权限认证)
├── trip-hotel/                   # 酒店模块(房源、预订)
├── trip-scenic/                  # 景点模块(门票、秒杀)
├── trip-order/                   # 订单模块(交易、支付)
├── trip-search/                  # 搜索模块(ES全文检索)
├── trip-chat/                   # AI客服模块(LLM对话)
└── trip-merchant/               # 商家模块(管理后台)
```

### 核心模块功能

| 模块 | 功能描述 | 端口 |
|------|----------|------|
| trip-gateway | API网关，统一入口，路由转发 | 80/8089 |
| trip-user | 用户注册/登录、JWT鉴权、VIP会员 | 8080 |
| trip-hotel | 酒店列表、房型详情、预订下单、日历价格、库存管理 | 8081 |
| trip-scenic | 景点列表、门票预订、分时预约、二维码验票、秒杀活动 | 8082 |
| trip-order | 订单创建、支付回调、订单状态管理、退改签 | 8083 |
| trip-search | 全文搜索、拼音纠错、热词排行、搜索建议 | 8084 |
| trip-chat | AI客服、多轮对话、意图识别、转人工 | 8085 |
| trip-merchant | 商家入驻、房源管理、订单处理、数据统计 | 8086 |
| trip-common | 公共模块，JwtUtils, RedisUtils, Result封装 | - |

### 架构图

```
                    ┌─────────────┐
                    │   Gateway   │ :80/8089
                    │   (网关)    │
                    └──────┬──────┘
                           │
        ┌──────────┬───────┼───────┬──────────┬─────────┐
        │          │       │       │          │         │
   ┌────▼────┐ ┌───▼───┐ ┌─▼────┐ ┌▼─────┐ ┌──▼────┐ ┌─▼────┐
   │  User   │ │ Hotel │ │Scenic│ │Order │ │Search │ │Chat  │
   │ :8080   │ │:8081  │ │:8082 │ │:8083 │ │:8084  │ │:8085 │
   └────┬────┘ └───┬───┘ └──┬───┘ └──────┘ └───────┘ └───┬───┘
        │          │       │        (Feign调用)            │
   ┌────▼───────────▼───────▼─────────────────────────────▼────┐
   │                      Nacos (服务注册/配置中心)               │
   │                         :8848                               │
   └──────────────────────────────────────────────────────────────┘
   ┌──────────────────┐  ┌──────────────────┐  ┌────────────────┐
   │      MySQL       │  │      Redis       │  │ Elasticsearch  │
   │      :3306      │  │      :6379       │  │     :9200      │
   └──────────────────┘  └──────────────────┘  └────────────────┘
```

---

## 项目结构

### 目录树

```
ai-trip-java/
├── pom.xml
├── .gitignore
├── sql/
│   └── init.sql                          # 数据库初始化脚本
├── trip-common/
│   ├── pom.xml
│   └── src/main/java/com/trip/common/
│       ├── config/
│       ├── constant/                     # 常量定义
│       ├── exception/                   # 自定义异常
│       ├── result/                      # 统一返回结果
│       └── utils/                        # 工具类
│           ├── JwtUtils.java            # JWT令牌工具
│           └── RedisUtils.java          # Redis工具(分布式锁、限流)
├── trip-gateway/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/trip/gateway/
│       │   ├── GatewayApplication.java # 网关启动类
│       │   └── config/
│       │       └── GlobalGatewayFilter.java
│       └── resources/
│           └── application.yml
├── trip-user/
│   ├── pom.xml
│   └── src/main/java/com/trip/user/
│       ├── TripUserApplication.java      # 启动类
│       ├── controller/                  # 控制器
│       │   └── UserController.java
│       ├── service/                     # 业务逻辑
│       │   ├── UserService.java
│       │   └── impl/
│       │       └── UserServiceImpl.java
│       ├── entity/                      # 实体类
│       │   └── User.java
│       ├── mapper/                      # 数据访问
│       │   └── UserMapper.java
│       └── dto/                         # 数据传输对象
│           ├── LoginDTO.java
│           └── RegisterDTO.java
├── trip-hotel/
│   ├── pom.xml
│   └── src/main/java/com/trip/hotel/
│       ├── controller/
│       │   └── HotelController.java
│       ├── service/
│       │   ├── HotelService.java
│       │   ├── FlashSaleService.java
│       │   └── impl/
│       │       ├── HotelServiceImpl.java
│       │       └── FlashSaleServiceImpl.java
│       ├── entity/
│       │   ├── Hotel.java
│       │   └── Room.java
│       ├── mapper/
│       │   ├── HotelMapper.java
│       │   ├── RoomMapper.java
│       │   └── FlashSaleMapper.java
│       ├── feign/                        # Feign客户端
│       │   ├── OrderFeignClient.java
│       │   ├── FeignClientConfig.java
│       │   └── fallback/
│       │       └── OrderFeignFallback.java
│       └── config/
│           ├── FeignRequestInterceptor.java
│           └── OkHttpRetryer.java
├── trip-scenic/
│   ├── pom.xml
│   └── src/main/java/com/trip/scenic/
│       ├── controller/
│       │   └── ScenicController.java
│       ├── service/
│       │   ├── ScenicService.java
│       │   ├── ScenicFlashSaleService.java
│       │   └── impl/
│       │       ├── ScenicServiceImpl.java
│       │       └── ScenicFlashSaleServiceImpl.java
│       ├── entity/
│       │   ├── Scenic.java
│       │   ├── ScenicFlashSale.java
│       │   └── FlashSaleOrder.java
│       ├── mapper/
│       │   ├── ScenicMapper.java
│       │   ├── ScenicFlashSaleMapper.java
│       │   └── FlashSaleOrderMapper.java
│       ├── feign/
│       │   ├── OrderFeignClient.java
│       │   └── fallback/
│       │       └── OrderFeignFallback.java
│       └── config/
│           ├── SentinelRuleConfig.java
│           ├── SentinelBlockHandler.java
│           └── FlashSaleInitializer.java
├── trip-order/
│   ├── pom.xml
│   └── src/main/java/com/trip/order/
│       ├── controller/
│       │   └── OrderController.java
│       ├── service/
│       │   ├── OrderService.java
│       │   └── impl/
│       │       └── OrderServiceImpl.java
│       ├── entity/
│       │   └── Order.java
│       ├── mapper/
│       │   └── OrderMapper.java
│       ├── feign/
│       │   └── OrderFeignClient.java
│       └── config/
├── trip-search/
│   ├── pom.xml
│   └── src/main/java/com/trip/search/
│       ├── controller/
│       │   └── SearchController.java
│       ├── service/
│       │   ├── SearchService.java
│       │   └── impl/
│       │       └── SearchServiceImpl.java
│       └── entity/
│           └── SearchDocument.java
├── trip-chat/
│   ├── pom.xml
│   └── src/main/java/com/trip/chat/
│       ├── ChatApplication.java
│       ├── controller/
│       │   └── ChatController.java
│       ├── service/
│       │   ├── ChatService.java
│       │   ├── AIChatService.java
│       │   └── impl/
│       │       ├── ChatServiceImpl.java
│       │       └── AIChatServiceImpl.java
│       ├── entity/
│       │   └── ChatSession.java
│       ├── mapper/
│       │   └── ChatSessionMapper.java
│       └── feign/
│           └── AIServiceFeignClient.java
└── trip-merchant/
    ├── pom.xml
    └── src/main/java/com/trip/merchant/
        ├── controller/
        │   └── MerchantController.java
        ├── service/
        │   ├── MerchantService.java
        │   └── impl/
        │       └── MerchantServiceImpl.java
        ├── entity/
        │   └── Merchant.java
        ├── mapper/
        │   └── MerchantMapper.java
        └── feign/
            ├── OrderFeignClient.java
            └── fallback/
                └── OrderFeignFallback.java
```

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8.0+
- Redis 7.x
- Elasticsearch 8.x
- Nacos (可选)

### 构建步骤

```bash
# 1. 克隆项目
git clone <repo-url>
cd ai-trip-java

# 2. 配置数据库
# 修改各模块 src/main/resources/application.yml 中的数据库连接

# 3. 初始化数据库
mysql -u root -p < init.sql

# 4. 构建项目
mvn clean package -DskipTests

# 5. 启动服务(按依赖顺序)
# 启动 trip-common (公共模块，无需运行)
# 启动 trip-user    (端口 8080)
# 启动 trip-order   (端口 8083)
# 启动 trip-hotel   (端口 8081)
# 启动 trip-scenic  (端口 8082)
# 启动 trip-search (端口 8084)
# 启动 trip-chat    (端口 8085)
# 启动 trip-merchant(端口 8086)
# 启动 trip-gateway (端口 8089)
```

### API测试

基础URL: `http://localhost:8089`

```bash
# 用户注册
curl -X POST http://localhost:8089/api/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","phone":"13800138000"}'

# 用户登录
curl -X POST http://localhost:8089/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# 酒店列表
curl http://localhost:8089/api/hotel/list

# 景点列表
curl http://localhost:8089/api/scenic/list
```

---

## 核心特性

### 1. 高并发处理

- **Redis分布式锁**: 秒杀场景防超卖
- **库存预热**: 活动开始前将库存加载到Redis
- **Sentinel限流**: 接口限流熔断保护
- **滑动窗口限流**: 防止恶意刷接口

### 2. 会员体系

| VIP等级 | 说明 |
|--------|------|
| 0 | 普通用户 |
| 1 | 铜牌VIP |
| 2 | 银牌VIP |
| 3 | 金牌VIP |
| 4 | 钻石VIP |

- 不同等级享有不同秒杀权限
- VIP专享库存和限购数量

### 3. AI智能客服

- 多轮对话��下文保持
- 旅游领域知识引导
- 会话超时自动关闭
- 待接入LLM API

### 4. 搜索功能

- Elasticsearch全文检索
- 搜索建议自动补全
- 热词排行统计
- 拼音模糊匹配

---

## 开发计划

### 第一阶段：基础搭建
1. 创建Maven项目结构
2. 配置SpringBoot基础依赖
3. 实现公共模块(common)
4. 搭建数据库表

### 第二阶段：核心模块
1. 用户模块(注册登录)
2. 酒店模块(列表+详情+预订)
3. 景点模块(列表+详情+预订)

### 第三阶段：功能完善
1. 订单模块
2. 搜索模块(ES集成)
3. 商家后台

### 第四阶段：AI客服
1. LLM API集成
2. 对话服务开发
3. 前端集成

### 第五阶段：优化部署
1. 性能优化
2. 安全加固
3. 容器化部署

---

## 面试亮点

| 亮点 | 说明 |
|------|------|
| 微服务架构 | SpringCloud + Nacos + OpenFeign |
| 高并发 | 秒杀系统Redis预减库存、分布式锁 |
| 分布式 | Redis缓存、ES搜索、Sentinel限流 |
| 完整业务 | 前后端分离、完整预订流程 |
| 工程化 | 模块化设计、规范开发流程 |
| 安全认证 | JWT令牌、密码加密 |

---

## 相关文档

- [技术架构文档](./docs/ARCHITECTURE.md)
- [API接口文档](./docs/API.md)
- [数据库设计文档](./docs/DATABASE.md)
- [部署指南](./docs/DEPLOY.md)

---

*文档版本: v1.0*
*最后更新: 2026-05-03*