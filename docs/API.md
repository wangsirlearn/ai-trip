# AI-Trip API 接口文档

## 一、接口规范

### 1.1 基础信息

| 项目 | 说明 |
|------|------|
| 基础URL | `http://localhost:8089` (Gateway) |
| 数据格式 | JSON |
| 编码 | UTF-8 |
| 认证方式 | Bearer Token (JWT) |

### 1.2 统一响应格式

**成功响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": { }
}
```

**失败响应**:
```json
{
  "code": 400,
  "msg": "error message",
  "data": null
}
```

### 1.3 公共Header

| Header | 必填 | 说明 |
|--------|------|------|
| Content-Type | 是 | application/json |
| Authorization | 否 | Bearer {token} |

### 1.4 状态码说明

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 (Token无效) |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 二、用户模块 API

### 2.1 用户注册

**请求**:
```
POST /api/user/register
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 (3-20字符) |
| password | String | 是 | 密码 (6-20字符) |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |

**示例**:
```json
{
  "username": "testuser",
  "password": "123456",
  "phone": "13800138000",
  "email": "test@example.com"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser"
  }
}
```

---

### 2.2 用户登录

**请求**:
```
POST /api/user/login
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**示例**:
```json
{
  "username": "testuser",
  "password": "123456"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "testuser",
      "phone": "13800138000",
      "role": 0,
      "vipLevel": 0
    }
  }
}
```

---

### 2.3 获取用户信息

**请求**:
```
GET /api/user/info
```

**Header**:
```
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "username": "testuser",
    "phone": "13800138000",
    "email": "test@example.com",
    "role": 0,
    "vipLevel": 0,
    "points": 0,
    "createTime": "2026-01-01 10:00:00"
  }
}
```

---

## 三、酒店模块 API

### 3.1 酒店列表

**请求**:
```
GET /api/hotel/list
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| city | String | 否 | 城市筛选 |
| checkInDate | String | 否 | 入住日期 (yyyy-MM-dd) |
| nights | Int | 否 | 入住晚数 |
| page | Int | 否 | 页码 (默认1) |
| size | Int | 否 | 每页数量 (默认10) |

**示例**:
```
GET /api/hotel/list?city=北京&checkInDate=2026-05-01&nights=2&page=1&size=10
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [
      {
        "id": 1,
        "name": "北京王府井希尔顿酒店",
        "address": "王府井大街88号",
        "city": "北京",
        "star": 5,
        "rating": 4.8,
        "facilities": ["WiFi", "停车", "早餐"],
        "images": ["https://..."],
        "minPrice": 698.00
      }
    ]
  }
}
```

---

### 3.2 酒店详情

**请求**:
```
GET /api/hotel/{id}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 酒店ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "name": "北京王府井希尔顿酒店",
    "address": "王府井大街88号",
    "city": "北京",
    "district": "东城区",
    "latitude": 39.916527,
    "longitude": 116.410467,
    "star": 5,
    "rating": 4.8,
    "facilities": ["WiFi", "停车", "早餐", "健身房", "游泳池"],
    "images": ["https://..."],
    "description": "酒店位于...",
    "merchantId": 1,
    "status": 1
  }
}
```

---

### 3.3 房型列表

**请求**:
```
GET /api/hotel/{id}/rooms
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 酒店ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "hotelId": 1,
      "name": "豪华大床房",
      "area": 35,
      "bedType": "大床",
      "maxOccupancy": 2,
      "price": 698.00,
      "inventory": 10,
      "images": ["https://..."]
    }
  ]
}
```

---

### 3.4 房型详情

**请求**:
```
GET /api/hotel/room/{id}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 房型ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "hotelId": 1,
    "name": "豪华大床房",
    "area": 35,
    "bedType": "大床",
    "maxOccupancy": 2,
    "price": 698.00,
    "inventory": 10,
    "images": ["https://..."]
  }
}
```

---

### 3.5 价格日历

**请求**:
```
GET /api/hotel/price/calendar
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| roomId | Long | 是 | 房型ID |
| startDate | String | 是 | 开始日期 |
| endDate | String | 是 | 结束日期 |

**示例**:
```
GET /api/hotel/price/calendar?roomId=1&startDate=2026-05-01&endDate=2026-05-07
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "roomId": 1,
    "prices": [
      {"date": "2026-05-01", "price": 698, "inventory": 10},
      {"date": "2026-05-02", "price": 698, "inventory": 10},
      {"date": "2026-05-03", "price": 798, "inventory": 8}
    ]
  }
}
```

---

### 3.6 酒店预订

**请求**:
```
POST /api/hotel/book
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| roomId | Long | 是 | 房型ID |
| checkInDate | String | 是 | 入住日期 |
| checkOutDate | String | 是 | 退房日期 |
| nights | Int | 是 | 入住晚数 |
| contactName | String | 是 | 联系人 |
| contactPhone | String | 是 | 联系电话 |

**示例**:
```json
{
  "roomId": 1,
  "checkInDate": "2026-05-01",
  "checkOutDate": "2026-05-03",
  "nights": 2,
  "contactName": "张三",
  "contactPhone": "13800138000"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "预订成功",
  "data": {
    "orderId": 1001,
    "orderNo": "HT2026050100001"
  }
}
```

---

## 四、景点模块 API

### 4.1 景点列表

**请求**:
```
GET /api/scenic/list
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| city | String | 否 | 城市筛选 |
| level | String | 否 | 景点级别 (5A/4A/3A) |
| page | Int | 否 | 页码 |
| size | Int | 否 | 每页数量 |

**示例**:
```
GET /api/scenic/list?city=北京&level=5A&page=1&size=10
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "id": 1,
        "name": "故宫博物院",
        "city": "北京",
        "level": "5A",
        "rating": 4.9,
        "ticketPrice": 60.00,
        "images": ["https://..."]
      }
    ]
  }
}
```

---

### 4.2 景点详情

**请求**:
```
GET /api/scenic/{id}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 景点ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "name": "故宫博物院",
    "city": "北京",
    "address": "北京市东城区景山前街4号",
    "level": "5A",
    "description": "世界上现存规模最大...",
    "openingHours": "08:30-17:00",
    "rating": 4.9,
    "ticketPrice": 60.00,
    "images": ["https://..."],
    "merchantId": 1,
    "status": 1
  }
}
```

---

### 4.3 门票预订

**请求**:
```
POST /api/scenic/book
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| scenicId | Long | 是 | 景点ID |
| visitDate | String | 是 | 游玩日期 |
| quantity | Int | 是 | 数量 |
| contactName | String | 是 | 联系人 |
| contactPhone | String | 是 | 联系电话 |

**示例**:
```json
{
  "scenicId": 1,
  "visitDate": "2026-05-01",
  "quantity": 2,
  "contactName": "张三",
  "contactPhone": "13800138000"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "预订成功",
  "data": {
    "orderId": 2001,
    "orderNo": "SJ2026050100001"
  }
}
```

---

### 4.4 门票核验

**请求**:
```
GET /api/scenic/verify/{code}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | String | 核验码 |

**响应**:
```json
{
  "code": 200,
  "msg": "核验成功",
  "data": {
    "orderNo": "SJ2026050100001",
    "scenicName": "故宫博物院",
    "visitDate": "2026-05-01",
    "quantity": 2,
    "status": "已使用"
  }
}
```

---

### 4.5 秒杀活动列表

**请求**:
```
GET /api/scenic/flash/sales
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| page | Int | 页码 |
| size | Int | 每页数量 |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "scenicId": 1,
        "scenicName": "故宫博物院",
        "salePrice": 9.90,
        "originalPrice": 60.00,
        "totalInventory": 100,
        "vipInventory": 50,
        "startTime": "2026-05-01 10:00:00",
        "endTime": "2026-05-03 10:00:00",
        "status": 1
      }
    ]
  }
}
```

---

### 4.6 秒杀详情

**请求**:
```
GET /api/scenic/flash/{id}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 秒杀活动ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "scenicId": 1,
    "scenicName": "故宫博物院",
    "salePrice": 9.90,
    "originalPrice": 60.00,
    "totalInventory": 100,
    "soldCount": 50,
    "vipInventory": 50,
    "vipSoldCount": 10,
    "limitPerUser": 1,
    "vipLimitPerUser": 2,
    "startTime": "2026-05-01 10:00:00",
    "endTime": "2026-05-03 10:00:00",
    "status": 1
  }
}
```

---

### 4.7 参与秒杀

**请求**:
```
POST /api/scenic/flash/seckill
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| flashSaleId | Long | 是 | 秒杀活动ID |
| quantity | Int | 是 | 数量 |

**示例**:
```json
{
  "flashSaleId": 1,
  "quantity": 1
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "秒杀成功",
  "data": {
    "orderId": 3001,
    "orderNo": "MS2026050100001"
  }
}
```

**异常响应**:
```json
{
  "code": 400,
  "msg": "库存不足",
  "data": null
}
```

---

## 五、订单模块 API

### 5.1 订单列表

**请求**:
```
GET /api/order/list
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| status | Int | 订单状态 (0待支付/1已支付/2已使用/3已取消/4退款) |
| page | Int | 页码 |
| size | Int | 每页数量 |

**示例**:
```
GET /api/order/list?status=0&page=1&size=10
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 10,
    "list": [
      {
        "id": 1001,
        "orderNo": "HT2026050100001",
        "type": 1,
        "typeName": "酒店",
        "targetName": "北京王府井希尔顿酒店",
        "totalAmount": 1396.00,
        "status": 0,
        "createTime": "2026-05-01 10:00:00"
      }
    ]
  }
}
```

---

### 5.2 订单详情

**请求**:
```
GET /api/order/{id}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 订单ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1001,
    "orderNo": "HT2026050100001",
    "type": 1,
    "targetId": 1,
    "targetName": "北京王府井希尔顿酒店",
    "checkInDate": "2026-05-01",
    "nights": 2,
    "totalAmount": 1396.00,
    "status": 0,
    "createTime": "2026-05-01 10:00:00",
    "payTime": null
  }
}
```

---

### 5.3 订单支付

**请求**:
```
POST /api/order/pay
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |
| payMethod | String | 是 | 支付方式 (alipay/wechat) |

**示例**:
```json
{
  "orderId": 1001,
  "payMethod": "alipay"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": {
    "orderId": 1001,
    "status": 1
  }
}
```

---

### 5.4 订单取消

**请求**:
```
POST /api/order/cancel
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |

**示例**:
```json
{
  "orderId": 1001
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "取消成功",
  "data": {
    "orderId": 1001,
    "status": 3
  }
}
```

---

## 六、搜索模块 API

### 6.1 搜索酒店

**请求**:
```
GET /api/search/hotel
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | 是 | 关键词 |
| city | String | 否 | 城市 |
| page | Int | 否 | 页码 |
| size | Int | 否 | 每页数量 |

**示例**:
```
GET /api/search/hotel?keyword=王府井&city=北京&page=1&size=10
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "id": 1,
        "name": "北京王府井希尔顿酒店",
        "address": "王府井大街88号",
        "rating": 4.8,
        "price": 698.00
      }
    ]
  }
}
```

---

### 6.2 ���索景点

**请求**:
```
GET /api/search/scenic
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | 是 | 关键词 |
| city | String | 否 | 城市 |
| page | Int | 否 | 页码 |
| size | Int | 否 | 每页数量 |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 30,
    "list": [
      {
        "id": 1,
        "name": "故宫博物院",
        "city": "北京",
        "level": "5A",
        "rating": 4.9,
        "ticketPrice": 60.00
      }
    ]
  }
}
```

---

### 6.3 搜索建议

**请求**:
```
GET /api/search/suggest
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | 是 | 关键词 |

**示例**:
```
GET /api/search/suggest?keyword=故宫
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    "故宫博物院",
    "故宫门票",
    "故宫一日游"
  ]
}
```

---

### 6.4 热词排行

**请求**:
```
GET /api/search/hot
```

**参数**: 无

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    {"keyword": "故宫", "count": 1000},
    {"keyword": "长城", "count": 800},
    {"keyword": "天坛", "count": 500}
  ]
}
```

---

## 七、商家模块 API

### 7.1 商家注册

**请求**:
```
POST /api/merchant/register
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| merchantName | String | 是 | 商家名称 |
| phone | String | 是 | 联系电话 |
| address | String | 是 | 地址 |

**示例**:
```json
{
  "username": "merchant1",
  "password": "123456",
  "merchantName": "XX国际旅行社",
  "phone": "010-12345678",
  "address": "北京市朝阳区xxx"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": {
    "merchantId": 1
  }
}
```

---

### 7.2 商家信息

**请求**:
```
GET /api/merchant/info
```

**Header**:
```
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 1,
    "name": "XX国际旅行社",
    "phone": "010-12345678",
    "address": "北京市朝阳区xxx",
    "status": 1,
    "createTime": "2026-01-01"
  }
}
```

---

### 7.3 商家订单

**请求**:
```
GET /api/merchant/orders
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| status | Int | 订单状态 |
| page | Int | 页码 |
| size | Int | 每页数量 |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [
      {
        "orderNo": "HT2026050100001",
        "userName": "张三",
        "targetName": "北京王府井希尔顿酒店",
        "totalAmount": 1396.00,
        "status": 1,
        "createTime": "2026-05-01 10:00:00"
      }
    ]
  }
}
```

---

### 7.4 数据统计

**请求**:
```
GET /api/merchant/statistics
```

**Header**:
```
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "todayOrderCount": 10,
    "todayAmount": 13960.00,
    "monthOrderCount": 300,
    "monthAmount": 300000.00
  }
}
```

---

### 7.5 订单处理

**请求**:
```
POST /api/merchant/order/handle
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |
| action | String | 是 | 操作 (confirm/reject) |

**示例**:
```json
{
  "orderId": 1001,
  "action": "confirm"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": null
}
```

---

## 八、AI客服模块 API

### 8.1 创建会话

**请求**:
```
POST /api/chat/session/create
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | String | 否 | 会话类型 (default) |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "sessionId": "chat_abc123def"
  }
}
```

---

### 8.2 获取会话

**请求**:
```
GET /api/chat/session/{sessionId}
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| sessionId | String | 会话ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "sessionId": "chat_abc123def",
    "userId": 1,
    "messages": [
      {"role": "user", "content": "我想预订北京的酒店", "time": "2026-05-01 10:00:00"},
      {"role": "assistant", "content": "好的，请问您计划什么时候入住？", "time": "2026-05-01 10:00:01"}
    ],
    "status": 0
  }
}
```

---

### 8.3 关闭会话

**请求**:
```
POST /api/chat/session/{sessionId}/close
```

**参数**:
| 参数名 | 类型 | 说明 |
|--------|------|------|
| sessionId | String | 会话ID |

**响应**:
```json
{
  "code": 200,
  "msg": "会话已关闭",
  "data": null
}
```

---

### 8.4 发送消息

**请求**:
```
POST /api/chat/send
```

**Header**:
```
Authorization: Bearer {token}
```

**参数**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| sessionId | String | 否 | 会话ID |
| message | String | 是 | 消息内容 |

**示例**:
```json
{
  "sessionId": "chat_abc123def",
  "message": "我想预订故宫附近的酒店"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "sessionId": "chat_abc123def",
    "reply": "为您找到以下故宫附近酒店..."
  }
}
```

---

## 九、错误码汇总

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/Token无效 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 用户名已存在 |
| 1002 | 用户名或密码错误 |
| 2001 | 酒店不存在 |
| 2002 | 房间已满 |
| 3001 | 景点不存在 |
| 3002 | 库存不足 |
| 3003 | 秒杀未开始 |
| 3004 | 秒杀已结束 |
| 3005 | 该用户已秒杀过 |
| 4001 | 订单不存在 |
| 4002 | 订单状态不允许此操作 |

---

*文档版本: v1.0*
*最后更新: 2026-05-03*