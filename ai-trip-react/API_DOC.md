# AI旅行平台 - 前端API接口文档

## 概述

本文档描述了React前端与后端服务之间的API接口。前端通过Axios发送HTTP请求，所有接口都遵循RESTful规范。

## 基础信息

- **基础URL**: `/api` (开发环境通过Vite代理到 `http://localhost:8080`)
- **请求格式**: JSON
- **认证方式**: Token (JWT) 放在请求头中

## 统一响应结构

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 状态码 (200=成功, 500=错误) |
| message | string | 提示信息 |
| data | object | 响应数据 |

---

## 一、用户模块 (User)

### 1.1 用户注册

**请求**
```
POST /api/user/register
Content-Type: application/json

{
  "username": "string",
  "password": "string",
  "phone": "string"
}
```

**响应**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

### 1.2 用户登录

**请求**
```
POST /api/user/login
Content-Type: application/json

{
  "username": "string",
  "password": "string"
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "user": {
      "id": 1,
      "username": "test",
      "phone": "13800138000",
      "role": 0
    },
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 1.3 获取用户信息

**请求**
```
GET /api/user/info
Header: token: <JWT_TOKEN>
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "test",
    "phone": "13800138000",
    "email": "test@example.com",
    "avatar": "https://...",
    "role": 0,
    "points": 100
  }
}
```

---

## 二、酒店模块 (Hotel)

### 2.1 获取酒店列表

**请求**
```
GET /api/hotel/list?city=上海&page=1&size=10
```

**参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| city | string | 城市筛选(可选) |
| page | int | 页码，默认1 |
| size | int | 每页数量，默认10 |

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "name": "上海外滩酒店",
        "city": "上海",
        "address": "中山东一路100号",
        "star": 5,
        "rating": 4.8
      }
    ],
    "page": 1,
    "size": 10,
    "total": 100
  }
}
```

### 2.2 获取酒店详情

**请求**
```
GET /api/hotel/{id}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "上海外滩酒店",
    "city": "上海",
    "address": "中山东一路100号",
    "star": 5,
    "rating": 4.8,
    "facilities": ["WiFi", "早餐", "停车"],
    "images": ["url1", "url2"]
  }
}
```

### 2.3 获取酒店房型列表

**请求**
```
GET /api/hotel/{id}/rooms
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "hotelId": 1,
      "name": "豪华大床房",
      "area": 45,
      "bedType": "大床",
      "maxOccupancy": 2,
      "price": 888.00,
      "inventory": 5
    }
  ]
}
```

### 2.4 价格日历查询

**请求**
```
GET /api/hotel/price/calendar?roomId=1&startDate=2026-04-01&endDate=2026-04-07
```

**参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| roomId | long | 房型ID |
| startDate | string | 开始日期 (yyyy-MM-dd) |
| endDate | string | 结束日期 (yyyy-MM-dd) |

---

## 三、景点模块 (Scenic)

### 3.1 获取景点列表

**请求**
```
GET /api/scenic/list?city=上海&page=1&size=10
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "name": "上海迪士尼乐园",
        "city": "上海",
        "level": "5A",
        "rating": 4.7,
        "ticketPrice": 475.00
      }
    ],
    "page": 1,
    "size": 10,
    "total": 50
  }
}
```

### 3.2 获取景点详情

**请求**
```
GET /api/scenic/{id}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "上海迪士尼乐园",
    "city": "上海",
    "address": "浦东新区川沙镇",
    "level": "5A",
    "rating": 4.7,
    "ticketPrice": 475.00,
    "openingHours": "08:30-20:30",
    "description": "...",
    "images": ["url1", "url2"]
  }
}
```

### 3.3 预订门票

**请求**
```
POST /api/scenic/book
Content-Type: application/json
Header: token: <JWT_TOKEN>

{
  "scenicId": 1
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "verifyCode": "a1b2c3d4",
    "scenicName": "上海迪士尼乐园",
    "price": "475"
  }
}
```

### 3.4 验票

**请求**
```
GET /api/scenic/verify/{code}
```

**响应**
```json
{
  "code": 200,
  "message": "验票成功",
  "data": null
}
```

---

## 四、订单模块 (Order)

### 4.1 创建订单

**请求**
```
POST /api/order/create
Content-Type: application/json
Header: token: <JWT_TOKEN>

{
  "type": 1,
  "targetId": 1,
  "targetName": "上海外滩酒店",
  "checkInDate": "2026-04-01",
  "nights": 2,
  "totalAmount": 1776
}
```

**参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| type | int | 业务类型 (1=酒店, 2=景点) |
| targetId | long | 目标ID |
| targetName | string | 目标名称 |
| checkInDate | string | 入住/游玩日期 |
| nights | int | 晚数 |
| totalAmount | decimal | 总金额 |

### 4.2 获取订单列表

**请求**
```
GET /api/order/list?status=0&page=1&size=10
Header: token: <JWT_TOKEN>
```

**参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| status | int | 订单状态筛选(可选) |
| page | int | 页码，默认1 |
| size | int | 每页数量，默认10 |

**订单状态**: 0=待支付, 1=已支付, 2=已使用, 3=已取消, 4=退款

### 4.3 支付订单

**请求**
```
POST /api/order/pay
Content-Type: application/json
Header: token: <JWT_TOKEN>

{
  "orderNo": "string"
}
```

### 4.4 取消订单

**请求**
```
POST /api/order/cancel
Content-Type: application/json
Header: token: <JWT_TOKEN>

{
  "orderNo": "string"
}
```

### 4.5 获取订单详情

**请求**
```
GET /api/order/{id}
Header: token: <JWT_TOKEN>
```

---

## 五、搜索模块 (Search)

### 5.1 搜索酒店

**请求**
```
GET /api/search/hotel?keyword=外滩&page=1&size=10
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "name": "上海外滩酒店",
        "city": "上海",
        "rating": 4.8,
        "price": 888
      }
    ],
    "total": 2,
    "page": 1,
    "size": 10
  }
}
```

### 5.2 搜索景点

**请求**
```
GET /api/search/scenic?keyword=迪士尼&page=1&size=10
```

### 5.3 搜索建议

**请求**
```
GET /api/search/suggest?prefix=上海
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": ["上海外滩酒店", "上海迪士尼"]
}
```

### 5.4 热词排行

**请求**
```
GET /api/search/hot
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"word": "上海", "count": 1000},
    {"word": "杭州", "count": 800},
    {"word": "迪士尼", "count": 600}
  ]
}
```

---

## 六、商家模块 (Merchant)

### 6.1 商家入驻

**请求**
```
POST /api/merchant/register
Content-Type: application/json

{
  "name": "string",
  "phone": "string",
  "email": "string"
}
```

**响应**
```json
{
  "code": 200,
  "message": "入驻申请已提交，请等待审核",
  "data": null
}
```

### 6.2 获取商家信息

**请求**
```
GET /api/merchant/info
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "测试商家",
    "status": 1
  }
}
```

### 6.3 获取商家订单

**请求**
```
GET /api/merchant/orders?page=1&size=10
```

### 6.4 数据统计

**请求**
```
GET /api/merchant/statistics
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalRevenue": 56800,
    "totalOrders": 68,
    "totalSales": 156800,
    "avgRating": 4.8,
    "todayOrders": 5,
    "todayRevenue": 3200
  }
}
```

### 6.5 处理订单

**请求**
```
POST /api/merchant/order/handle
Content-Type: application/json

{
  "orderNo": "string",
  "action": 1
}
```

**参数**: action - 操作 (1=确认, 2=拒绝)

---

## 七、AI客服模块 (Chat)

### 7.1 创建会话

**请求**
```
POST /api/chat/session/create

{
  "userId": 1  // 可选
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "sessionId": "abc123def456"
  }
}
```

### 7.2 获取会话

**请求**
```
GET /api/chat/session/{sessionId}
```

### 7.3 关闭会话

**请求**
```
POST /api/chat/session/{sessionId}/close
```

### 7.4 发送消息

**请求**
```
POST /api/chat/send
Content-Type: application/json

{
  "sessionId": "abc123def456",
  "message": "你好"
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "reply": "收到消息: 你好",
    "sessionId": "abc123def456"
  }
}
```

---

## 错误码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 401 | 未授权 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 前端API调用示例

### 使用方式

```javascript
// 导入API函数
import { login, getUserInfo } from '@/api/user'
import { getHotelList } from '@/api/hotel'

// 登录
const handleLogin = async () => {
  const res = await login({ username: 'test', password: '123456' })
  console.log(res.data)
}

// 获取酒店列表
const loadHotels = async () => {
  const res = await getHotelList({ city: '上海', page: 1, size: 10 })
  console.log(res.data.list)
}
```

### 请求拦截器

前端已在 `src/api/index.js` 中配置了请求拦截器，会自动将token添加到请求头中：

```javascript
config.headers.token = localStorage.getItem('token')
```

### 响应拦截器

响应拦截器会自动处理常见错误，包括：
- 401错误：自动清除token并跳转到登录页
- 500错误：提示服务器错误
- 网络错误：提示网络错误
