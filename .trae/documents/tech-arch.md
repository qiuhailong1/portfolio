# 社区生活服务平台前端 - 技术架构文档

## 1. 架构设计

```mermaid
flowchart TB
    subgraph Frontend["前端层"]
        UI["React UI 组件"]
        State["状态管理 (Context)"]
        Router["路由管理"]
    end
    
    subgraph Gateway["网关层"]
        GW["Spring Cloud Gateway :8080"]
        Auth["JWT 认证过滤器"]
    end
    
    subgraph Services["微服务层"]
        AuthSvc["认证服务 :8081"]
        ResidentSvc["住户服务 :8082"]
        RepairSvc["报修服务 :8083"]
        VisitorSvc["访客服务 :8084"]
        AnnounceSvc["公告服务 :8085"]
    end
    
    UI --> Router
    Router --> State
    State --> GW
    GW --> Auth
    Auth --> AuthSvc
    Auth --> ResidentSvc
    Auth --> RepairSvc
    Auth --> VisitorSvc
    Auth --> AnnounceSvc
```

## 2. 技术栈说明

### 2.1 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| React | 18.x | UI 框架 |
| TypeScript | 5.x | 类型安全 |
| Vite | 5.x | 构建工具 |
| TailwindCSS | 3.x | 样式框架 |
| Axios | 1.x | HTTP 请求 |
| React Router | 6.x | 路由管理 |
| Lucide React | 最新 | 图标库 |

### 2.2 初始化工具

- **Vite Init**: `npm create vite@latest frontend -- --template react-ts`

### 2.3 后端服务

| 服务 | 端口 | 状态 |
|------|------|------|
| Eureka Server | 8761 | 服务注册中心 |
| Gateway | 8080 | API 网关 + JWT 鉴权 |
| Auth Service | 8081 | 认证服务 |
| Resident Service | 8082 | 住户服务 |
| Repair Service | 8083 | 报修服务 |
| Visitor Service | 8084 | 访客服务 |
| Announcement Service | 8085 | 公告服务 |

## 3. 路由定义

| 路由路径 | 页面名称 | 权限 |
|----------|----------|------|
| /login | 登录页面 | 公开 |
| /resident | 住户工作台 | RESIDENT |
| /resident/houses | 房屋管理 | RESIDENT |
| /resident/repair | 报修申请 | RESIDENT |
| /resident/visitor | 访客预约 | RESIDENT |
| /resident/announcement | 公告列表 | RESIDENT |
| /property | 物业工作台 | PROPERTY |
| /property/orders | 工单管理 | PROPERTY |
| /property/announce | 公告发布 | PROPERTY |
| /property/visitors | 访客审核 | PROPERTY |

## 4. API 接口定义

### 4.1 TypeScript 类型定义

```typescript
// 用户相关
interface User {
  id: number;
  username: string;
  realName: string;
  role: 'RESIDENT' | 'PROPERTY';
}

interface LoginRequest {
  username: string;
  password: string;
}

interface LoginResponse {
  code: number;
  message: string;
  data: {
    token: string;
    userId: number;
    username: string;
    realName: string;
    role: string;
  };
}

// 房屋相关
interface House {
  id: number;
  userId: number;
  building: string;
  unit: string;
  roomNumber: string;
  status: number;
  createTime: string;
}

// 报修相关
interface RepairOrder {
  id: number;
  userId: number;
  houseId: number;
  title: string;
  description: string;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED';
  repairmanId?: number;
  repairmanName?: string;
  createTime: string;
}

interface RepairSubmitRequest {
  userId: number;
  houseId: number;
  title: string;
  description: string;
}

// 访客相关
interface Visitor {
  id: number;
  residentUserId: number;
  houseId: number;
  visitorName: string;
  visitorPhone: string;
  visitTime: string;
  accessCode: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  createTime: string;
}

interface VisitorApplyRequest {
  residentUserId: number;
  houseId: number;
  visitorName: string;
  visitorPhone: string;
  visitTime: string;
}

// 公告相关
interface Announcement {
  id: number;
  title: string;
  content: string;
  publisherName: string;
  isTop: number;
  createTime: string;
}
```

### 4.2 API 请求封装

```typescript
// api/client.ts
const API_BASE = 'http://localhost:8080';

const request = async (config: AxiosRequestConfig) => {
  const token = localStorage.getItem('token');
  return axios({
    ...config,
    baseURL: API_BASE,
    headers: {
      ...config.headers,
      Authorization: token ? `Bearer ${token}` : '',
    },
  });
};
```

## 5. 状态管理设计

### 5.1 全局状态

```typescript
interface AppState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  houses: House[];
  repairOrders: RepairOrder[];
  visitors: Visitor[];
  announcements: Announcement[];
}
```

### 5.2 Context 结构

- **AuthContext**: 用户认证状态、登录/登出方法
- **HouseContext**: 房屋数据、绑定/解绑方法
- **RepairContext**: 报修数据、提交/查询方法
- **VisitorContext**: 访客数据、预约方法
- **AnnouncementContext**: 公告数据、已读标记

## 6. 组件结构

```
src/
├── api/
│   ├── client.ts          # Axios 客户端配置
│   ├── auth.ts            # 认证 API
│   ├── house.ts           # 房屋 API
│   ├── repair.ts          # 报修 API
│   ├── visitor.ts         # 访客 API
│   └── announcement.ts    # 公告 API
├── components/
│   ├── common/
│   │   ├── Button.tsx     # 通用按钮
│   │   ├── Card.tsx       # 通用卡片
│   │   ├── Input.tsx      # 通用输入框
│   │   ├── Modal.tsx      # 通用弹窗
│   │   ├── Table.tsx      # 通用表格
│   │   └── Badge.tsx      # 状态标签
│   ├── layout/
│   │   ├── Sidebar.tsx    # 左侧导航栏
│   │   ├── Header.tsx     # 顶部导航
│   │   └── Layout.tsx     # 页面布局容器
│   └── resident/
│   │   ├── HouseCard.tsx  # 房屋卡片
│   │   ├── RepairForm.tsx # 报修表单
│   │   ├── RepairList.tsx # 报修列表
│   │   ├── VisitorForm.tsx# 访客预约表单
│   │   └── AnnounceCard.tsx# 公告卡片
│   └── property/
│   │   ├── OrderTable.tsx # 工单表格
│   │   ├── OrderDetail.tsx# 工单详情
│   │   ├── AnnounceEditor.tsx# 公告编辑器
│   │   └── VisitorTable.tsx# 访客表格
├── contexts/
│   ├── AuthContext.tsx    # 认证上下文
│   └── AppContext.tsx     # 应用上下文
├── pages/
│   ├── Login.tsx          # 登录页
│   ├── ResidentHome.tsx   # 住户工作台
│   ├── PropertyHome.tsx   # 物业工作台
│   ├── Houses.tsx         # 房屋管理
│   ├── Repair.tsx         # 报修页面
│   ├── Visitor.tsx        # 访客页面
│   ├── Announcement.tsx   # 公告页面
│   └── Orders.tsx         # 工单管理
├── hooks/
│   ├── useAuth.ts         # 认证 Hook
│   ├── useApi.ts          # API Hook
│   └── useToast.ts        # 提示 Hook
├── types/
│   └── index.ts           # 类型定义
├── utils/
│   ├── storage.ts         # 本地存储
│   ├── format.ts          # 格式化工具
│   └── validate.ts        # 验证工具
├── App.tsx                 # 应用入口
├── main.tsx               # 渲染入口
└── index.css              # 全局样式
```

## 7. 项目目录结构

```
frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── (组件结构如上)
├── package.json
├── vite.config.ts
├── tailwind.config.js
├── tsconfig.json
└── index.html
```

## 8. 开发规范

### 8.1 代码规范

- 使用 TypeScript 严格模式
- 组件使用函数式组件 + Hooks
- 样式使用 TailwindCSS utility-first
- API 调用统一通过 api/ 目录封装
- 状态管理使用 Context + Hooks

### 8.2 响应式断点

| 断点名称 | 最小宽度 | 布局变化 |
|----------|----------|----------|
| sm | 640px | 移动端基础 |
| md | 768px | 底部 Tab 导航 |
| lg | 1024px | 图标导航栏 |
| xl | 1280px | 完整导航栏 |
| 2xl | 1536px | 宽屏优化 |

### 8.3 错误处理

- API 错误统一捕获并显示 Toast 提示
- 401 错误自动跳转登录页
- 网络错误显示重试按钮
- 表单验证错误显示字段级提示