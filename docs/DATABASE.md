# AI-Trip 数据库设计文档

## 一、数据库概述

### 1.1 数据库信息

| 项目 | 说明 |
|------|------|
| 数据库名 | trip |
| 字符集 | utf8mb4 |
| 排序规则 | utf8mb4_unicode_ci |
| 存储引擎 | InnoDB |

### 1.2 表清单

| 序号 | 表名 | 说明 |
|------|------|------|
| 1 | user | 用户表 |
| 2 | hotel | 酒店表 |
| 3 | room | 房型表 |
| 4 | scenic | 景点表 |
| 5 | orders | 订单表 |
| 6 | chat_session | 会话表 |
| 7 | favorite | 收藏表 |
| 8 | scenic_flash_sale | 景点秒杀表 |
| 9 | flash_sale_order | 秒杀订单表 |

---

## 二、用户表 (user)

### 2.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| username | VARCHAR(50) | 是 | 用户名，唯一 |
| password | VARCHAR(100) | 是 | 密码（MD5加密） |
| phone | VARCHAR(20) | 否 | 手机号 |
| email | VARCHAR(50) | 否 | 邮箱 |
| avatar | VARCHAR(255) | 否 | 头像URL |
| role | TINYINT | 否 | 角色 (默认0) |
| vip_level | TINYINT | 否 | VIP等级 (默认0) |
| vip_expire_time | DATETIME | 否 | VIP过期时间 |
| points | INT | 否 | 积分 (默认0) |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 2.2 字段说明

**角色说明 (role)**:
| 值 | 说明 |
|------|------|
| 0 | 普通用户 |
| 1 | 商家 |
| 2 | 管理员 |

**VIP等级 (vip_level)**:
| 值 | 说明 |
|------|------|
| 0 | 普通用户 |
| 1 | 铜牌VIP |
| 2 | 银牌VIP |
| 3 | 金牌VIP |
| 4 | 钻石VIP |

### 2.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| uk_username | username | 唯一索引 |

### 2.4 测试数据

| username | password | phone | role | vip_level |
|----------|----------|-------|------|----------|
| admin | admin | 13800000000 | 2 | 0 |
| merchant | merchant | 13800000001 | 1 | 0 |
| test | test | 13800000002 | 0 | 0 |
| vip_bronze | 123456 | 13800000003 | 0 | 1 |
| vip_silver | 123456 | 13800000004 | 0 | 2 |
| vip_gold | 123456 | 13800000005 | 0 | 3 |
| vip_diamond | 123456 | 13800000006 | 0 | 4 |

---

## 三、酒店表 (hotel)

### 3.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| name | VARCHAR(100) | 是 | 酒店名称 |
| address | VARCHAR(255) | 是 | 地址 |
| city | VARCHAR(50) | 是 | 城市 |
| district | VARCHAR(50) | 否 | 区域 |
| latitude | DECIMAL(10,7) | 否 | 纬度 |
| longitude | DECIMAL(10,7) | 否 | 经度 |
| star | TINYINT | 否 | 星级 (1-5) |
| rating | DECIMAL(3,1) | 否 | 评分 |
| facilities | JSON | 否 | 设施列表 |
| images | JSON | 否 | 图片列表 |
| merchant_id | BIGINT | 否 | 商家ID |
| status | TINYINT | 否 | 状态 (默认1) |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 3.2 字段说明

**设施说明 (facilities)**:
```
["早餐", "停车", "WiFi", "健身房", "游泳池"]
```

**状态说明 (status)**:
| 值 | 说明 |
|------|------|
| 0 | 下架 |
| 1 | 上架 |

### 3.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| idx_city | city | 普通索引 |
| idx_merchant_id | merchant_id | 普通索引 |

### 3.4 测试数据

| name | city | star | rating |
|------|------|------|--------|
| 上海外滩酒店 | 上海 | 5 | 4.8 |
| 上海静安香格里拉 | 上海 | 5 | 4.9 |
| 杭州西湖四季 | 杭州 | 5 | 4.7 |

---

## 四、房型表 (room)

### 4.1 表结构

| 字段名 | 类型 | ��填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| hotel_id | BIGINT | 是 | 酒店ID |
| name | VARCHAR(50) | 是 | 房型名称 |
| area | INT | 否 | 面积(㎡) |
| bed_type | VARCHAR(20) | 否 | 床型 |
| max_occupancy | INT | 否 | 最大入住人数 |
| price | DECIMAL(10,2) | 是 | 价格 |
| inventory | INT | 否 | 库存 |
| images | JSON | 否 | 图片列表 |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 4.2 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| idx_hotel_id | hotel_id | 普通索引 |

### 4.3 测试数据

| hotel_id | name | area | bed_type | max_occupancy | price | inventory |
|---------|------|------|---------|-------------|-------|----------|
| 1 | 豪华大床房 | 45 | 大床 | 2 | 888.00 | 10 |
| 1 | 行政套房 | 80 | 大床 | 2 | 1688.00 | 5 |
| 2 | 高级双床房 | 40 | 双床 | 2 | 698.00 | 15 |

---

## 五、景点表 (scenic)

### 5.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| name | VARCHAR(100) | 是 | 景点名称 |
| city | VARCHAR(50) | 是 | 城市 |
| address | VARCHAR(255) | 否 | 地址 |
| level | VARCHAR(20) | 否 | 级别 |
| description | TEXT | 否 | 简介 |
| opening_hours | VARCHAR(100) | 否 | 开放时间 |
| rating | DECIMAL(3,1) | 否 | 评分 |
| images | JSON | 否 | 图片列表 |
| ticket_price | DECIMAL(10,2) | 否 | 门票价格 |
| merchant_id | BIGINT | 否 | 商家ID |
| status | TINYINT | 否 | 状态 (默认1) |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 5.2 字段说明

**景点级别 (level)**:
| 值 | 说明 |
|------|------|
| 5A | 5A级景点 |
| 4A | 4A级景点 |
| 3A | 3A级景点 |

### 5.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| idx_city | city | 普通索引 |
| idx_merchant_id | merchant_id | 普通索引 |

### 5.4 测试数据

| name | city | level | rating | ticket_price |
|------|------|-------|--------|-------------|
| 上海迪士尼乐园 | 上海 | 5A | 4.7 | 475.00 |
| 东方明珠广播电视塔 | 上海 | 5A | 4.5 | 199.00 |
| 西湖 | 杭州 | 5A | 4.8 | 0.00 |

---

## 六、订单表 (orders)

### 6.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| order_no | VARCHAR(32) | 是 | 订单编号，唯一 |
| user_id | BIGINT | 是 | 用户ID |
| type | TINYINT | 是 | 类型 |
| target_id | BIGINT | 是 | 目标ID |
| target_name | VARCHAR(100) | 是 | 目标名称 |
| check_in_date | DATE | 是 | 入住/游玩日期 |
| nights | INT | 否 | 入住晚数 |
| total_amount | DECIMAL(10,2) | 是 | 总金额 |
| status | TINYINT | 否 | 状态 (默认0) |
| create_time | DATETIME | 否 | 创建时间 |
| pay_time | DATETIME | 否 | 支付时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 6.2 字段说明

**订单类型 (type)**:
| 值 | 说明 |
|------|------|
| 1 | 酒店 |
| 2 | 景点 |

**订单状态 (status)**:
| 值 | 说明 |
|------|------|
| 0 | 待支付 |
| 1 | 已支付 |
| 2 | 已使用 |
| 3 | 已取消 |
| 4 | 退款 |

### 6.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| uk_order_no | order_no | 唯一索引 |
| idx_user_id | user_id | 普通索引 |
| idx_status | status | 普通索引 |

### 6.4 订单编号规则

```
{type}{yyyyMMdd}{6位自增序号}
示例: HT2026050100001 (酒店订单)
      SJ2026050100001 (景点订单)
```

---

## 七、会话表 (chat_session)

### 7.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| user_id | BIGINT | 否 | 用户ID |
| session_id | VARCHAR(32) | 是 | 会话ID |
| messages | JSON | 否 | 消息历史 |
| status | TINYINT | 否 | 状态 (默认0) |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 7.2 字段说明

**会话状态 (status)**:
| 值 | 说明 |
|------|------|
| 0 | 活跃 |
| 1 | 已结束 |

**消息格式 (messages)**:
```json
[
  {"role": "user", "content": "消息内容", "time": "2026-05-01 10:00:00"},
  {"role": "assistant", "content": "回复内容", "time": "2026-05-01 10:00:01"}
]
```

### 7.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| idx_session_id | session_id | 普通索引 |
| idx_user_id | user_id | 普通索引 |

---

## 八、收藏表 (favorite)

### 8.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| user_id | BIGINT | 是 | 用户ID |
| type | TINYINT | 是 | 类型 |
| target_id | BIGINT | 是 | 目标ID |
| create_time | DATETIME | 否 | 创建时间 |

### 8.2 字段说明

**收藏类型 (type)**:
| 值 | 说明 |
|------|------|
| 1 | 酒店 |
| 2 | 景点 |

### 8.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| uk_user_target | (user_id, type, target_id) | 唯一索引 |
| idx_user_id | user_id | 普通索引 |

---

## 九、景点秒杀表 (scenic_flash_sale)

### 9.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| scenic_id | BIGINT | 是 | 景点ID |
| scenic_name | VARCHAR(100) | 是 | 景点名称 |
| city | VARCHAR(50) | 否 | 城市 |
| original_price | DECIMAL(10,2) | 是 | 原价 |
| sale_price | DECIMAL(10,2) | 是 | 秒杀价 |
| total_inventory | INT | 是 | 总库存 |
| remaining_inventory | INT | 是 | 剩余库存 |
| vip_only | TINYINT | 否 | 是否VIP专享 (默认0) |
| vip_min_level | TINYINT | 否 | VIP最低等级要求 |
| vip_inventory | INT | 否 | VIP专享库存 |
| vip_remaining_inventory | INT | 否 | VIP剩余库存 |
| limit_per_user | INT | 否 | 每人限购数量 |
| vip_limit_per_user | INT | 否 | VIP限购数量 |
| start_time | DATETIME | 是 | 开始时间 |
| end_time | DATETIME | 是 | 结束时间 |
| status | TINYINT | 否 | 状态 (默认0) |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 9.2 字段说明

**秒杀状态 (status)**:
| 值 | 说明 |
|------|------|
| 0 | 未开始 |
| 1 | 进行中 |
| 2 | 已结束 |

### 9.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| idx_scenic_id | scenic_id | 普通索引 |
| idx_start_time | start_time | 普通索引 |

### 9.4 测试数据

| scenic_id | scenic_name | original_price | sale_price | total_inventory | start_time | end_time |
|----------|------------|-------------|-----------|-------------|------------|----------|
| 1 | 上海迪士尼乐园 | 475.00 | 299.00 | 100 | 2026-05-01 10:00:00 | 2026-05-03 22:00:00 |
| 2 | 东方明珠广播电视塔 | 199.00 | 99.00 | 200 | 2026-05-01 10:00:00 | 2026-05-03 22:00:00 |

---

## 十、秒杀订单表 (flash_sale_order)

### 10.1 表结构

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | BIGINT | 是 | 主键，自增 |
| flash_sale_id | BIGINT | 是 | 秒杀活动ID |
| user_id | BIGINT | 是 | 用户ID |
| user_vip_level | TINYINT | 否 | 购买时VIP等级 |
| scenic_id | BIGINT | 是 | 景点ID |
| scenic_name | VARCHAR(100) | 是 | 景点名称 |
| quantity | INT | 是 | 购买数量 |
| price | DECIMAL(10,2) | 是 | 购��价�� |
| order_no | VARCHAR(32) | 是 | 订单编号 |
| status | TINYINT | 否 | 状态 (默认0) |
| pay_time | DATETIME | 否 | 支付时间 |
| create_time | DATETIME | 否 | 创建时间 |
| update_time | DATETIME | 否 | 更新时间 |

### 10.2 字段说明

**秒杀订单状态 (status)**:
| 值 | 说明 |
|------|------|
| 0 | 待支付 |
| 1 | 已支付 |
| 2 | 已取消 |
| 3 | 已退款 |

### 10.3 索引

| 索引名 | 字段 | 类型 |
|--------|------|------|
| PRIMARY | id | 主键 |
| uk_user_flash | (user_id, flash_sale_id) | 唯一索引 |
| idx_order_no | order_no | 普通索引 |
| idx_user_id | user_id | 普通索引 |

### 10.4 订单编号规则

```
MS{yyyyMMdd}{6位自增序号}
示例: MS2026050100001
```

---

## ER图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│    user    │       │   hotel    │       │   scenic   │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id (PK)    │       │ id (PK)    │       │ id (PK)    │
│ username   │       │ name       │       │ name       │
│ password   │       │ city      ���┼───────┼─ city     │
│ phone      │       │ merchant_id│       │ merchant_id│
│ role       │       │ star      │       │ level      │
│ vip_level  │       │ rating    │       │ rating    │
│ points     │       │ status   │       │ status    │
└─────────────┘       └─────────────┘       └─────────────┘
       │                      │                      │
       │              ┌─────▼─────┐              │
       │              │   room    │
       │              ├─────────────┤
       │              │ id (PK)   │
       │              │ hotel_id(FK)│───────────┘
       │              │ name      │
       │              │ price    │
       │              │ inventory│
       │              └─────────────┘
       │
       │              ┌─────────────┐       ┌──────────────────┐
       │              │  orders    │       │scenic_flash_sale │
       │              ├───────────┤       ├─────────────────┤
       │              │ id (PK)   │       │ id (PK)         │
       └──────────────┼─ user_id(FK)│       │ scenic_id (FK) │
                     │ type      │       │ original_price  │
                     │ target_id │       │ sale_price    │
                     │ status   │       │ total_inventory│
                     └──────────┘       │ start_time   │
                                     │ end_time    │
                                     │ status     │
                                     └───────────┘
                                            │
                                            │ ┌──────────────────┐
                                            │ │flash_sale_order │
                                            │ ├──────────────┤
                                            └┼│ id (PK)     │
                                             │ flash_sale_id│
                                             │ user_id(FK)│
                                             │ order_no │
                                             │ status  │
                                             └────────┘
```

---

## 初始化SQL

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS trip DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE trip;

-- 执行表创建脚本 (详见 sql/init.sql)
```

---

*文档版本: v1.0*
*最后更新: 2026-05-03*