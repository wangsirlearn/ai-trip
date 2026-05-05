# AI旅行平台 (AI-Trip)

综合性在线旅游预订平台，支持酒店民宿预订、景点门票购买、机票查询、旅游攻略等功能，并提供AI智能客服7×24小时服务。

> **文档导航**
> - [技术架构文档](./ARCHITECTURE.md)
> - [API接口文档](./API.md)
> - [数据库设计文档](./DATABASE.md)
> - [部署指南](./DEPLOY.md)

---

## 一、项目概述

### 1.1 项目简介

| 属性 | 说明 |
|------|------|
| 项目名称 | AI-Trip 旅行平台 |
| 项目类型 | 微服务架构 |
| 对标产品 | 携程、美团酒旅、去哪儿、飞猪 |
| 核心功能 | 酒店预订、景点门票、AI客服、订单管理 |

### 1.2 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | SpringBoot 3.2.0 |
| 微服务 | SpringCloud 2023.0.0 |
| 服务注册/配置 | Nacos |
| 限流熔断 | Sentinel |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7.x |
| 搜索引擎 | Elasticsearch 8.x |
| 安全 | JWT |
| AI客服 | LLM API (文心一言/通义千问) |
| 构建工具 | Maven |

### 1.3 项目版本

- **当前版本**: 1.0.0
- **Java版本**: 17
- **最后更新**: 2026-05-04

---

## 二、模块架构

### 2.1 模块列表

```
ai-trip-java/
├── pom.xml                 # 父项目
├── trip-common/            # 公共模块(工具类、常量、异常)
├── trip-user/              # 用户模块(登录注册、权限)
├── trip-hotel/             # 酒店模块(房源、预订)
├── trip-scenic/            # 景点模块(门票、预约)
├── trip-order/             # 订单模块(交易、支付)
├── trip-search/            # 搜索模块(ES全文检索)
├── trip-merchant/          # 商家模块(管理后台)
├── trip-chat/              # AI客服模块(LLM对话)
└── trip-gateway/          # API网关
```

### 2.2 模块说明

| 模块 | 端口 | 状态 | 说明 |
|------|------|------|------|
| trip-common | - | ✅ 完整 | 公共组件(Result/JWT/Redis) |
| trip-user | 8081 | ✅ 完整 | 用户注册/登录、JWT鉴权 |
| trip-hotel | 8082 | ✅ 完整 | 酒店列表、预订、秒杀、收藏 |
| trip-scenic | 8083 | ✅ 完整 | 景点、门票、秒杀抢购 |
| trip-order | 8084 | ✅ 完整 | 订单创建、支付、取消 |
| trip-search | 8085 | ✅ 完整 | ES全文搜索、建议、热词 |
| trip-merchant | 8086 | ✅ 完整 | 商户入驻、订单处理、统计 |
| trip-chat | 8087 | ✅ 完整 | AI客服、多轮对话 |
| trip-gateway | 8080 | ✅ 完整 | API网关、路由、鉴权 |

---

## 三、数据库设计

### 3.1 核心表结构

#### 用户表 (user)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码(加密) |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(50) | 邮箱 |
| avatar | VARCHAR(255) | 头像 |
| role | TINYINT | 角色(0普通用户/1商家/2管理员) |
| points | INT | 积分 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 酒店表 (hotel)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 酒店名称 |
| address | VARCHAR(255) | 地址 |
| city | VARCHAR(50) | 城市 |
| district | VARCHAR(50) | 区域 |
| latitude | DECIMAL(10,7) | 纬度 |
| longitude | DECIMAL(10,7) | 经度 |
| star | TINYINT | 星级(1-5) |
| rating | DECIMAL(3,1) | 评分 |
| facilities | JSON | 设施(早餐/停车/WiFi等) |
| images | JSON | 图片列表 |
| merchant_id | BIGINT | 商家ID |
| status | TINYINT | 状态(0下架/1上架) |
| create_time | DATETIME | 创建时间 |

#### 房型表 (room)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| hotel_id | BIGINT | 酒店ID |
| name | VARCHAR(50) | 房型名称 |
| area | INT | 面积(㎡) |
| bed_type | VARCHAR(20) | 床型 |
| max_occupancy | INT | 最大入住人数 |
| price | DECIMAL(10,2) | 价格 |
| inventory | INT | 库存 |
| images | JSON | 图片列表 |

#### 景点表 (scenic)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 景点名称 |
| city | VARCHAR(50) | 城市 |
| address | VARCHAR(255) | 地址 |
| level | VARCHAR(20) | 级别(5A/4A/3A) |
| description | TEXT | 简介 |
| opening_hours | VARCHAR(100) | 开放时间 |
| rating | DECIMAL(3,1) | 评分 |
| images | JSON | 图片列表 |
| ticket_price | DECIMAL(10,2) | 门票价格 |
| merchant_id | BIGINT | 商家ID |

#### 订单表 (orders)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_no | VARCHAR(32) | 订单编号 |
| user_id | BIGINT | 用户ID |
| type | TINYINT | 类型(1酒店/2景点) |
| target_id | BIGINT | 目标ID(酒店/景点ID) |
| target_name | VARCHAR(100) | 目标名称 |
| check_in_date | DATE | 入住/游玩日期 |
| nights | INT | 入住晚数 |
| total_amount | DECIMAL(10,2) | 总金额 |
| status | TINYINT | 状态(0待支付/1已支付/2已使用/3已取消/4退款) |
| create_time | DATETIME | 创建时间 |
| pay_time | DATETIME | 支付时间 |

#### 会话表 (chat_session)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| session_id | VARCHAR(32) | 会话ID |
| messages | JSON | 消息历史 |
| status | TINYINT | 状态(0活跃/1结束) |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

---

## 四、API设计

### 4.1 用户模块 (trip-user:8081)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/register | POST | 用户注册 |
| /api/user/login | POST | 用户登录 |
| /api/user/info | GET | 获取用户信息 |

### 4.2 酒店模块 (trip-hotel:8082)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/hotel/list | GET | 酒店列表(分页+筛选) |
| /api/hotel/{id} | GET | 酒店详情 |
| /api/hotel/{id}/rooms | GET | 房型列表 |
| /api/hotel/price/calendar | GET | 价格日历 |
| /api/hotel/book | POST | 酒店预订 |
| /api/hotel/favorite | POST | 收藏酒店 |
| /api/hotel/ranking | GET | 酒店热度排名 |
| /api/hotel/flash/list | GET | 秒杀列表 |
| /api/hotel/flash/seckill | POST | 秒杀抢购 |

### 4.3 景点模块 (trip-scenic:8083)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/scenic/list | GET | 景点列表 |
| /api/scenic/{id} | GET | 景点详情 |
| /api/scenic/book | POST | 预订门票 |
| /api/scenic/verify/{code} | GET | 验票 |
| /api/scenic/flash/sales | GET | 秒杀列表 |
| /api/scenic/flash/seckill | POST | 秒杀抢购 |

### 4.4 订单模块 (trip-order:8084)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/order/create | POST | 创建订单 |
| /api/order/list | GET | 订单列表 |
| /api/order/pay | POST | 支付订单 |
| /api/order/cancel | POST | 取消订单 |
| /api/order/confirm | POST | 确认订单 |
| /api/order/{id} | GET | 订单详情 |
| /api/order/merchant/list | GET | 商家订单列表 |

### 4.5 搜索模块 (trip-search:8085)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/search/hotel | GET | 搜索酒店 |
| /api/search/scenic | GET | 搜索景点 |
| /api/search/suggest | GET | 搜索建议 |
| /api/search/hot | GET | 热词排行 |

### 4.6 商家模块 (trip-merchant:8086)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/merchant/register | POST | 商家入驻 |
| /api/merchant/info | GET | 获取商家信息 |
| /api/merchant/orders | GET | 获取商家订单 |
| /api/merchant/statistics | GET | 数据统计 |
| /api/merchant/order/handle | POST | 处理订单 |

### 4.7 AI客服模块 (trip-chat:8087)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/chat/session/create | POST | 创建会话 |
| /api/chat/session/{sessionId} | GET | 获取会话 |
| /api/chat/session/{sessionId}/close | POST | 关闭会话 |
| /api/chat/send | POST | 发送消息 |

### 4.8 API网关 (trip-gateway:8080)

| 路由 | 目标服务 |
|------|----------|
| /api/user/** | trip-user |
| /api/hotel/** | trip-hotel |
| /api/scenic/** | trip-scenic |
| /api/order/** | trip-order |
| /api/search/** | trip-search |
| /api/merchant/** | trip-merchant |
| /api/chat/** | trip-chat |

---

## 五、搜索模块设计

### 5.1 ES索引结构

#### 酒店索引 (hotel)

| 字段 | 类型 | 分词器 | 说明 |
|------|------|--------|------|
| id | Long | - | 主键 |
| name | Text | ik_max_word | 酒店名称 |
| city | Keyword | - | 城市 |
| district | Keyword | - | 区域 |
| address | Text | ik_max_word | 地址 |
| star | Keyword | - | 星级 |
| rating | Double | - | 评分 |
| price | Double | - | 价格 |
| facilities | Text | ik_max_word | 设施 |
| images | Text | - | 图片 |
| viewCount | Integer | - | 浏览次数 |
| createTime | Date | - | 创建时间 |

#### 景点索引 (scenic)

| 字段 | 类型 | 分词器 | 说明 |
|------|------|--------|------|
| id | Long | - | 主键 |
| name | Text | ik_max_word | 景点名称 |
| city | Keyword | - | 城市 |
| address | Text | ik_max_word | 地址 |
| level | Keyword | - | 级别 |
| description | Text | ik_max_word | 简介 |
| openingHours | Keyword | - | 开放时间 |
| rating | Double | - | 评分 |
| ticketPrice | Double | - | 门票价格 |
| images | Text | - | 图片 |
| viewCount | Integer | - | 浏览次数 |
| createTime | Date | - | 创建时间 |

### 5.2 搜索算法

| 功能 | 查询类型 | 字段权重 |
|------|---------|----------|
| 酒店搜索 | MultiMatchQuery | name^2 + city + address + facilities |
| 景点搜索 | MultiMatchQuery | name^2 + city + address + description |
| 搜索建议 | PrefixQuery | name字段前缀匹配 |
| 热词排行 | RangeQuery | viewCount > 0 按降序 |

---

## 六、项目结构

### 6.1 目录树

```
ai-trip-java/
├── pom.xml                                    # 父项目
├── PROJECT_README.md                         # 项目文档
│
├── trip-common/                              # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/trip/common/
│       ├── annotation/RequireLogin.java     # 登录注解
│       ├── config/                         # 配置类
│       │   ├── FeignRequestInterceptor.java
│       │   ├── OkHttpRetryer.java
│       │   └── RedissonConfig.java
│       ├── constant/Constants.java          # 常量定义
│       ├── exception/BusinessException.java # 业务异常
│       ├── interceptor/LoginInterceptor.java # 登录拦截器
│       ├── result/Result.java             # 统一响应
│       └── utils/
│           ├── JwtUtils.java              # JWT工具
│           └── RedisUtils.java          # Redis工具
│
├── trip-user/                               # 用户模块
│   ├── pom.xml
│   └── src/main/java/com/trip/user/
│       ├── controller/UserController.java
│       ├── service/
│       ├── mapper/
│       ├── entity/User.java
│       └── dto/
│
├── trip-hotel/                             # 酒店模块
│   ├── pom.xml
│   └── src/main/java/com/trip/hotel/
│       ├── controller/HotelController.java
│       ├── service/
│       ├── mapper/
│       ├── entity/
│       ├── feign/
│       └── config/SentinelRuleConfig.java
│
├── trip-scenic/                            # 景点模块
│   ├── pom.xml
│   └── src/main/java/com/trip/scenic/
│
├── trip-order/                             # 订单模块
│   ├── pom.xml
│   └── src/main/java/com/trip/order/
│       ├── controller/OrderController.java
│       ├── service/
│       ├── mapper/
│       └── entity/Order.java
│
├── trip-search/                            # 搜索模块
│   ├── pom.xml
│   └── src/main/java/com/trip/search/
│       ├── controller/SearchController.java
│       ├── service/
│       │   ├── SearchService.java
│       │   └── impl/SearchServiceImpl.java
│       └── entity/
│           ├── HotelDocument.java
│           └── ScenicDocument.java
│
├── trip-merchant/                          # 商家模块
│   ├── pom.xml
│   └── src/main/java/com/trip/merchant/
│
├── trip-chat/                            # AI客服模块
│   ├── pom.xml
│   └── src/main/java/com/trip/chat/
│
└── trip-gateway/                        # API网关
    ├── pom.xml
    └── src/main/java/com/trip/gateway/
        ├── GatewayApplication.java
        └── config/GlobalGatewayFilter.java
```

---

## 七、面��亮点说明

| 亮点 | 说明 |
|------|------|
| 高并发 | 秒杀系统Redis预减库存、Sentinel限流 |
| 分布式 | Nacos服务注册、ES搜索、Redis缓存 |
| AI应用 | LLM集成、智能对话、知识引导 |
| 完整项目 | 前后端分离、完整业务流程 |
| 工程化 | 模块化设计、规范开发流程 |

---

## 八、部署说明

### 8.1 环境要求

| 组件 | 版本 |
|------|------|
| JDK | 17 |
| Maven | 3.9+ |
| MySQL | 8.0+ |
| Redis | 7.x |
| Elasticsearch | 8.x |
| Nacos | 2.x |

### 8.2 启动顺序

1. 启动 Nacos
2. 启动 MySQL + Redis + ES
3. 启动 trip-common
4. 启动各业务模块
5. 启动 trip-gateway

---

## 九、代码规范

### 9.1 分层规范

```
controller/   → 处理请求和响应
service/      → 业务逻辑处理
mapper/       → 数据访问(MYSQL)
entity/       → 数据实体
dto/         → 数据传输对象
config/       → 配置文件
feign/        → 远程调用
```

### 9.2 命名规范

| 类型 | 命名规则 |
|------|----------|
| Controller | XxxController.java |
| Service | XxxService.java, XxxServiceImpl.java |
| Mapper | XxxMapper.java |
| Entity | Xxx.java |
| Config | XxxConfig.java |

---

*文档版本: v2.0*
*最后更新: 2026-05-04*