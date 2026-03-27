# AI旅行平台 - 后端接口文档

## 通用说明

### 基础信息
- 基础URL: `http://localhost:8080`
- 协议: HTTP
- 响应格式: JSON

### 统一响应结构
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

### 认证方式
- 除公开接口外，其他接口需要在请求头中添加 `token` 字段
- Token格式: JWT

---

## 一、用户模块 (User)

### 1.1 用户注册
**URL:** `/api/user/register`  
**方法:** POST  
**Content-Type:** application/json

**请求参数:**
```json
{
  "username": "string",
  "password": "string",
  "phone": "string"
}
```

| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| username | 是 | string | 用户名 |
| password | 是 | string | 密码 |
| phone | 否 | string | 手机号 |

**响应示例:**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

---

### 1.2 用户登录
**URL:** `/api/user/login`  
**方法:** POST  
**Content-Type:** application/json

**请求参数:**
```json
{
  "username": "string",
  "password": "string"
}
```

| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| username | 是 | string | 用户名 |
| password | 是 | string | 密码 |

**响应示例:**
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

---

### 1.3 获取用户信息
**URL:** `/api/user/info`  
**方法:** GET  
**认证:** 需要 (Header: token)  

**响应示例:**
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
**URL:** `/api/hotel/list`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| city | 否 | string | 城市筛选 |
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

**响应示例:**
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
    "size": 10
  }
}
```

---

### 2.2 获取酒店详情
**URL:** `/api/hotel/{id}`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| id | 酒店ID |

**响应示例:**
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

---

### 2.3 获取酒店房型列表
**URL:** `/api/hotel/{id}/rooms`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| id | 酒店ID |

**响应示例:**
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

---

### 2.4 获取房型详情
**URL:** `/api/hotel/room/{id}`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| id | 房型ID |

---

### 2.5 价格日历查询
**URL:** `/api/hotel/price/calendar`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| roomId | 是 | long | 房型ID |
| startDate | 是 | string | 开始日期 (yyyy-MM-dd) |
| endDate | 是 | string | 结束日期 (yyyy-MM-dd) |

---

## 三、景点模块 (Scenic)

### 3.1 获取景点列表
**URL:** `/api/scenic/list`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| city | 否 | string | 城市筛选 |
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

**响应示例:**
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
    "size": 10
  }
}
```

---

### 3.2 获取景点详情
**URL:** `/api/scenic/{id}`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| id | 景点ID |

---

### 3.3 预订门票
**URL:** `/api/scenic/book`  
**方法:** POST  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| scenicId | 是 | long | 景点ID |

**响应示例:**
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

---

### 3.4 验票
**URL:** `/api/scenic/verify/{code}`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| code | 验票码 |

**响应示例:**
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
**URL:** `/api/order/create`  
**方法:** POST  
**认证:** 需要  
**Content-Type:** application/json

**请求参数:**
```json
{
  "type": 1,
  "targetId": 1,
  "targetName": "上海外滩酒店",
  "checkInDate": "2026-04-01",
  "nights": 2,
  "totalAmount": 1776
}
```

| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| type | 是 | int | 业务类型 (1=酒店, 2=景点) |
| targetId | 是 | long | 目标ID |
| targetName | 是 | string | 目标名称 |
| checkInDate | 是 | string | 入住/游玩日期 |
| nights | 是 | int | 晚数 |
| totalAmount | 是 | decimal | 总金额 |

---

### 4.2 获取订单列表
**URL:** `/api/order/list`  
**方法:** GET  
**认证:** 需要

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| status | 否 | int | 订单状态筛选 |
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

**订单状态:** 0=待支付, 1=已支付, 2=已使用, 3=已取消, 4=退款

---

### 4.3 支付订单
**URL:** `/api/order/pay`  
**方法:** POST  
**认证:** 需要

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| orderNo | 是 | string | 订单编号 |

---

### 4.4 取消订单
**URL:** `/api/order/cancel`  
**方法:** POST  
**认证:** 需要

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| orderNo | 是 | string | 订单编号 |

---

### 4.5 获取订单详情
**URL:** `/api/order/{id}`  
**方法:** GET  
**认证:** 需要

**路径参数:**
| 参数 | 说明 |
|------|------|
| id | 订单ID |

---

## 五、搜索模块 (Search)

### 5.1 搜索酒店
**URL:** `/api/search/hotel`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| keyword | 是 | string | 搜索关键词 |
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

**响应示例:**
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

---

### 5.2 搜索景点
**URL:** `/api/search/scenic`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| keyword | 是 | string | 搜索关键词 |
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

---

### 5.3 搜索建议
**URL:** `/api/search/suggest`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| prefix | 是 | string | 前缀 |

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": ["上海外滩酒店", "上海迪士尼"]
}
```

---

### 5.4 热词排行
**URL:** `/api/search/hot`  
**方法:** GET  

**响应示例:**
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
**URL:** `/api/merchant/register`  
**方法:** POST  
**Content-Type:** application/json

**请求参数:**
```json
{
  "name": "string",
  "phone": "string",
  "email": "string"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "入驻申请已提交，请等待审核",
  "data": null
}
```

---

### 6.2 获取商家信息
**URL:** `/api/merchant/info`  
**方法:** GET  

**响应示例:**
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

---

### 6.3 获取商家订单
**URL:** `/api/merchant/orders`  
**方法:** GET  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| page | 否 | int | 页码，默认1 |
| size | 否 | int | 每页数量，默认10 |

---

### 6.4 数据统计
**URL:** `/api/merchant/statistics`  
**方法:** GET  

**响应示例:**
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

---

### 6.5 处理订单
**URL:** `/api/merchant/order/handle`  
**方法:** POST  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| orderNo | 是 | string | 订单编号 |
| action | 是 | int | 操作 (1=确认, 2=拒绝) |

---

## 七、AI客服模块 (Chat)

### 7.1 创建会话
**URL:** `/api/chat/session/create`  
**方法:** POST  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| userId | 否 | long | 用户ID |

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "sessionId": "abc123def456"
  }
}
```

---

### 7.2 获取会话
**URL:** `/api/chat/session/{sessionId}`  
**方法:** GET  

**路径参数:**
| 参数 | 说明 |
|------|------|
| sessionId | 会话ID |

---

### 7.3 关闭会话
**URL:** `/api/chat/session/{sessionId}/close`  
**方法:** POST  

**路径参数:**
| 参数 | 说明 |
|------|------|
| sessionId | 会话ID |

---

### 7.4 发送消息
**URL:** `/api/chat/send`  
**方法:** POST  

**请求参数:**
| 参数 | 必填 | 类型 | 说明 |
|------|------|------|------|
| sessionId | 是 | string | 会话ID |
| message | 是 | string | 消息内容 |

**响应示例:**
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

## 附录：错误码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 500 | 服务器错误 |
| 401 | 未授权 |
| 404 | 资源不存在 |
| 400 | 请求参数错误 |