# AI旅行平台 - React前端项目

## 项目介绍

AI旅行平台是一个智能旅行预订前端应用，基于React框架开发，使用Element Plus作为UI组件库。项目与后端AI旅行平台（Java微服务）配套使用，提供酒店预订、景点门票、订单管理等功能。

## 技术栈

- **框架**: React 18
- **路由**: React Router DOM 6
- **UI组件库**: Element Plus
- **状态管理**: Zustand
- **网络请求**: Axios
- **构建工具**: Vite
- **日期处理**: Day.js

## 项目结构

```
ai-trip-react/
├── src/
│   ├── api/                 # API请求模块
│   │   ├── index.js         # Axios配置
│   │   ├── user.js          # 用户模块
│   │   ├── hotel.js         # 酒店模块
│   │   ├── scenic.js        # 景点模块
│   │   ├── order.js         # 订单模块
│   │   ├── search.js        # 搜索模块
│   │   ├── merchant.js      # 商家模块
│   │   └── chat.js          # AI客服模块
│   │
│   ├── components/          # 公共组件
│   │   ├── Header/          # 顶部导航栏
│   │   ├── Footer/          # 页脚
│   │   ├── Layout/          # 布局组件
│   │   ├── HotelCard/       # 酒店卡片
│   │   ├── ScenicCard/      # 景点卡片
│   │   └── OrderCard/       # 订单卡片
│   │
│   ├── pages/               # 页面组件
│   │   ├── Home/            # 首页
│   │   ├── Login/           # 登录/注册
│   │   ├── HotelList/       # 酒店列表
│   │   ├── HotelDetail/     # 酒店详情
│   │   ├── ScenicList/      # 景点列表
│   │   ├── ScenicDetail/    # 景点详情
│   │   ├── OrderList/       # 订单列表
│   │   ├── Search/          # 搜索结果
│   │   ├── Merchant/        # 商家中心
│   │   ├── Chat/            # AI客服
│   │   └── Profile/         # 个人中心
│   │
│   ├── store/               # 状态管理
│   │   └── index.js
│   │
│   ├── utils/               # 工具函数
│   │   └── index.js
│   │
│   ├── router/              # 路由配置
│   │   └── index.jsx
│   │
│   ├── main.jsx             # 入口文件
│   ├── App.jsx              # 主应用
│   └── index.css            # 全局样式
│
├── package.json
├── vite.config.js
└── index.html
```

## 功能模块

### 1. 用户模块
- 用户注册
- 用户登录
- 获取用户信息
- 个人中心

### 2. 酒店模块
- 酒店列表（支持城市筛选）
- 酒店详情
- 房型列表
- 房间预订

### 3. 景点模块
- 景点列表（支持城市筛选）
- 景点详情
- 门票预订

### 4. 订单模块
- 创建订单
- 订单列表
- 订单支付
- 订单取消

### 5. 搜索模块
- 搜索酒店
- 搜索景点
- 搜索建议
- 热词排行

### 6. 商家模块
- 商家入驻
- 商家信息
- 订单管理
- 数据统计

### 7. AI客服模块
- 智能对话
- 会话管理

## 快速开始

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

## 配置说明

### API代理配置

在 `vite.config.js` 中配置了API代理，将 `/api` 请求代理到后端服务：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

如需修改后端地址，请修改 `target` 配置。

### 环境变量

如需使用环境变量，可以创建 `.env` 文件：

```
VITE_API_BASE_URL=http://localhost:8080
```

## 页面路由

| 路径 | 页面 | 说明 |
|------|------|------|
| / | Home | 首页 |
| /login | Login | 登录/注册 |
| /hotel | HotelList | 酒店列表 |
| /hotel/:id | HotelDetail | 酒店详情 |
| /scenic | ScenicList | 景点列表 |
| /scenic/:id | ScenicDetail | 景点详情 |
| /orders | OrderList | 订单列表 |
| /search | Search | 搜索结果 |
| /merchant | Merchant | 商家中心 |
| /chat | Chat | AI客服 |
| /profile | Profile | 个人中心 |

## 与后端对接

本项目需要与AI旅行平台后端（Java微服务）配套使用。后端应运行在 `http://localhost:8080`。

后端项目地址：`../ai-trip-java`

## 浏览器支持

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## 许可证

MIT License
