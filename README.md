## 社区生活服务平台 - 运行指南

### 技术架构
- Spring Boot 2.7.x + Spring Cloud 2021.x
- Eureka 服务发现
- Spring Cloud Gateway 路由网关
- Spring Cloud Stream + RabbitMQ 异步消息
- Sentinel 限流
- Seata 分布式事务（可选）

### 快速启动

#### 1. 启动顺序（按顺序启动）
```bash
# 1. Eureka 服务注册中心
cd eureka-server && mvn spring-boot:run

# 2. API 网关
cd gateway && mvn spring-boot:run

# 3. 认证服务
cd auth-service && mvn spring-boot:run

# 4. 住户服务
cd resident-service && mvn spring-boot:run

# 5. 报修服务
cd repair-service && mvn spring-boot:run

# 6. 访客服务
cd visitor-service && mvn spring-boot:run

# 7. 公告服务
cd announcement-service && mvn spring-boot:run

# 8. 消息通知服务
cd notification-service && mvn spring-boot:run
```

#### 2. 访问地址
| 服务 | 端口 | 地址 |
|------|------|------|
| Eureka | 8761 | http://localhost:8761 |
| Gateway | 8080 | http://localhost:8080 |
| Auth | 8081 | http://localhost:8081 |
| Resident | 8082 | http://localhost:8082 |
| Repair | 8083 | http://localhost:8083 |
| Visitor | 8084 | http://localhost:8084 |
| Announcement | 8085 | http://localhost:8085 |
| Notification | 8086 | http://localhost:8086 |

#### 3. 测试账号
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 物业管理员 |
| resident1 | resident123 | 住户 |

#### 4. API 示例
```bash
# 登录获取 Token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"resident1","password":"resident123"}'

# 提交报修单（携带 Token）
curl -X POST http://localhost:8080/api/repair/submit \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"userId":4,"houseId":1,"title":"水管漏水","description":"厨房水龙头漏水"}'
```

### AI智能服务 (ai-service :8087)
集成大语言模型能力，提供智能对话、流式输出、Function Calling业务调度、RAG知识库检索增强、对话记忆持久化、业务数据智能分析等功能。
配置环境变量: AI_API_KEY, AI_BASE_URL, AI_MODEL
