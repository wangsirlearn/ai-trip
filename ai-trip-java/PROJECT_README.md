# AI旅行平台 (AI-Trip) 项目文档

## 一、项目概述

### 1.1 项目简介
综合性在线旅游预订平台，支持酒店民宿预订、景点门票购买、机票查询、旅游攻略等功能，并提供AI智能客服7×24小时服务。

### 1.2 对标产品
- 携程 (Ctrip)
- 美团酒旅
- 去哪儿
- 飞猪

### 1.3 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | SpringBoot 3.x |
| 微服务 | SpringCloud (可选单体) |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7.x |
| 搜索引擎 | Elasticsearch 8.x |
| 消息队列 | RabbitMQ |
| 安全 | JWT + SpringSecurity |
| AI客服 | LLM API (文心一言/通义千问) |
| 前端 | Vue3 + Element Plus |
| 构建 | Maven |

---

## 二、模块架构

### 2.1 模块划分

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
└── trip-chat/              # AI客服模块(LLM对话)
```

### 2.2 核心模块功能

| 模块 | 功能描述 |
|------|----------|
| user | 用户注册/登录、JWT鉴权、会员积分、收藏夹 |
| hotel | 酒店列表、房型详情、预订下单、日历价格、库存管理 |
| scenic | 景点列表、门票预订、分时预约、二维码验票 |
| order | 订单创建、支付回调、订单状态管理、退改签 |
| search | 全文搜索、拼音纠错、热词排行、搜索建议 |
| merchant | 商家入驻、房源管理、订单处理、数据统计 |
| chat | AI客服、多轮对话、意图识别、转人工 |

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

### 4.1 用户模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/register | POST | 注册 |
| /api/user/login | POST | 登录 |
| /api/user/info | GET | 获取用户信息 |

### 4.2 酒店模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/hotel/list | GET | 酒店列表(分页+筛选) |
| /api/hotel/{id} | GET | 酒店详情 |
| /api/hotel/{id}/rooms | GET | 房型列表 |
| /api/hotel/price/calendar | GET | 价格日历 |

### 4.3 景点模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/scenic/list | GET | 景点列表 |
| /api/scenic/{id} | GET | 景点详情 |
| /api/scenic/book | POST | 预订门票 |
| /api/scenic/verify/{code} | GET | 验票 |

### 4.4 搜索模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/search/hotel | GET | 搜索酒店 |
| /api/search/scenic | GET | 搜索景点 |
| /api/search/suggest | GET | 搜索建议 |
| /api/search/hot | GET | 热词排行 |

### 4.5 商家模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/merchant/register | POST | 商家入驻 |
| /api/merchant/info | GET | 获取商家信息 |
| /api/merchant/orders | GET | 获取商家订单 |
| /api/merchant/statistics | GET | 数据统计 |
| /api/merchant/order/handle | POST | 处理订单 |

### 4.6 AI客服模块

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/chat/session/create | POST | 创建会话 |
| /api/chat/session/{sessionId} | GET | 获取会话 |
| /api/chat/session/{sessionId}/close | POST | 关闭会话 |
| /api/chat/send | POST | 发送消息 |

---

## 五、AI客服设计

### 5.1 对话流程
```
用户发送消息 → Session创建/复用 → 历史消息组装 → LLM API调用 
→ 敏感词过滤 → 响应返回 → 消息存储 → 前端展示
```

### 5.2 功能要点
- 多轮对话上下文保持
- 旅游领域知识引导
- 转人工触发机制
- 响应时间控制(<1s)
- 会话超时自动关闭

### 5.3 LLM调用示例
```java
// Prompt模板
String prompt = "你是AI旅行助手，请根据以下上下文回答用户问题。\n" +
    "上下文：{context}\n" +
    "用户问题：{question}\n" +
    "回答要求：简洁准确，符合旅游场景。";
```

---

## 六、项目结构

### 6.1 目录树

```
ai-trip-java/
├── pom.xml
├── trip-common/
│   ├── pom.xml
│   └── src/main/java/com/trip/common/
│       ├── config/
│       ├── exception/
│       ├── result/
│       ├── utils/
│       └── constant/
├── trip-user/
│   ├── pom.xml
│   └── src/main/java/com/trip/user/
│       ├── controller/
│       ├── service/
│       ├── mapper/
│       ├── entity/
│       └── dto/
├── trip-hotel/
│   ├── pom.xml
│   └── src/main/java/com/trip/hotel/
│       ├── controller/
│       ├── service/
│       ├── mapper/
│       └── entity/
├── trip-scenic/
│   ├── pom.xml
│   └── src/main/java/com/trip/scenic/
├── trip-order/
│   ├── pom.xml
│   └── src/main/java/com/trip/order/
├── trip-search/
│   ├── pom.xml
│   └── src/main/java/com/trip/search/
│       ├── entity/
│       ├── service/
│       └── controller/
├── trip-merchant/
│   ├── pom.xml
│   └── src/main/java/com/trip/merchant/
│       ├── controller/
│       ├── service/
│       ├── mapper/
│       └── entity/
└── trip-chat/
    ├── pom.xml
    └── src/main/java/com/trip/chat/
        ├── controller/
        ├── service/
        ├── mapper/
        └── entity/
```

---

## 七、开发计划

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

## 八、面试亮点说明

| 亮点 | 说明 |
|------|------|
| 高并发 | 秒杀系统Redis预减库存、MQ异步下单 |
| 分布式 | Canal数据同步、ES搜索、Redis缓存 |
| AI应用 | LLM集成、智能对话、知识引导 |
| 完整项目 | 前后端分离、完整业务流程 |
| 工程化 | 模块化设计、规范开发流程 |

---

*文档版本: v1.0*
*最后更新: 2026-03-26*