# Travel Planning Agents

基于多智能体协作架构的智能旅游规划系统，使用 LangChain4j 和 Spring Boot 构建。系统通过 6 个专业 Agent 协同工作，结合 RAG 知识增强技术，为用户提供个性化、预算可控的旅行规划方案。

## 项目展示

### 首页与功能

| 首页 | 功能特性 |
|:---:|:---:|
| ![首页](docs/images/index.png) | ![功能特性](docs/images/feature.png) |

### 用户认证

| 登录 | 注册 |
|:---:|:---:|
| ![登录](docs/images/login.png) | ![注册](docs/images/register.png) |

### 规划过程

| 规划进度 | 规划结果 |
|:---:|:---:|
| ![开始规划](docs/images/planning.png) | ![规划结果](docs/images/result.png) |

### 结果详情

| 交通方案 | 酒店推荐 |
|:---:|:---:|
| ![交通方案](docs/images/result-Transportation.png) | ![酒店推荐](docs/images/result-Hotel.png) |

| 活动安排 | 预算明细 |
|:---:|:---:|
| ![活动安排](docs/images/result-Activity.png) | ![预算明细](docs/images/result-Budget.png) |

---

## 技术亮点

### 1. 多智能体协作架构

系统采用 **Pipeline + Parallel** 混合编排模式，6 个专业 Agent 分工协作：

```
用户请求 → DestinationAnalysisAgent → TravelPlanAgent 
                                              ↓
                                    ┌─────────┼─────────┐
                                    ↓         ↓         ↓
                            TransportSearchAgent  HotelSearchAgent  ActivitySearchAgent
                                    └─────────┬─────────┘
                                              ↓
                                    BudgetValidationAgent
                                              ↓
                                          输出结果
```

**架构特点**：
- **AgentFactory 统一管理**：通过工厂模式创建 Agent 实例，支持依赖注入和生命周期管理
- **AiServices 动态构建**：利用 LangChain4j 的 AiServices 将接口定义与实现解耦
- **装饰器模式增强**：通过 LoggingAgent 包装器实现统一的日志记录和性能监控

### 2. RAG 知识增强

集成向量数据库实现检索增强生成，提升规划质量：

- **文档处理流水线**：Markdown 文档 → TextSplitter 分块 → Embedding 向量化 → DashVector 存储
- **语义检索**：基于余弦相似度的向量检索，支持 minScore 阈值过滤
- **上下文注入**：检索结果作为 System Prompt 的补充上下文，增强 LLM 的领域知识

### 3. SSE 实时进度推送

基于 Server-Sent Events 实现规划过程的实时可视化：

- **异步执行架构**：独立的 `sseExecutor` 线程池处理长连接，避免阻塞主线程
- **进度消息标准化**：定义 `ProgressMessage` DTO，包含阶段、Agent、状态、进度百分比
- **超时与异常处理**：300s 超时配置，完善的异常捕获和错误推送机制

### 4. 并行搜索优化

利用 `CompletableFuture` 实现交通、酒店、活动的并行搜索：
**性能收益**：串行执行约需 15-20s，并行优化后降至 5-8s

### 5. 智能重规划机制

预算校验失败时自动触发重规划：

- **阈值配置**：支持 `budget-threshold` 配置超支容忍度（默认 1.2 倍）
- **迭代优化**：最多 3 次重规划尝试，每次根据超支情况调整策略
- **反馈闭环**：将预算校验结果作为上下文反馈给 TravelPlanAgent

### 6. Prompt 注入防护

多层安全机制防止 Prompt 注入攻击：

- **危险模式检测**：预定义 20+ 种危险关键词和模式（如 "ignore previous instruction"）
- **输入清洗**：控制字符过滤、长度限制、JSON 转义处理
- **上下文隔离**：RAG 检索结果使用 `[参考资料]...[/参考资料]` 标签隔离

### 7. 动态 Prompt 管理

基于 YAML 的 Prompt 模板配置：

- **热加载支持**：Prompt 模板存储在 `resources/prompts/` 目录，支持运行时更新
- **结构化管理**：按 Agent 分类组织，支持 system/user 消息模板
- **变量插值**：支持 `{variable}` 占位符动态替换

---

## 技术难点与解决方案

### 难点一：多智能体协作中的状态管理与错误传播

**问题描述**：多个 Agent 顺序执行时，如何保证状态一致性？某个 Agent 失败时如何优雅降级？

**解决方案**：
1. **Orchestrator 编排器模式**：引入 `TravelPlanOrchestrator` 作为中央协调器，统一管理执行流程
2. **请求 ID 追踪**：每个请求生成唯一 `requestId`，贯穿整个调用链，便于日志追踪
3. **异常隔离与传播**：使用 `try-catch` 包裹每个 Agent 调用，捕获异常后通过 SSE 推送错误消息
4. **历史记录持久化**：每次规划创建 `TravelPlanHistory` 记录，支持失败状态标记和原因存储

### 难点二：LLM 响应延迟与用户体验

**问题描述**：LLM 推理耗时较长（单次调用 3-10s），用户等待体验差

**解决方案**：
1. **SSE 流式推送**：实时推送每个阶段的进度，让用户感知系统正在工作
2. **并行执行**：将独立的搜索任务（交通、酒店、活动）并行化，减少总耗时
3. **异步线程池**：配置独立的 `agentExecutor` 线程池，核心线程数 5，最大线程数 20
4. **超时控制**：LLM 调用配置 60s 超时，SSE 连接配置 300s 超时

### 难点三：Prompt 注入安全风险

**问题描述**：用户输入可能包含恶意指令，诱导 LLM 泄露系统信息或执行非预期操作

**解决方案**：
1. **多层检测机制**：
   - 关键词黑名单检测（"ignore", "forget", "system prompt" 等）
   - 正则模式匹配（`(?i)(ignore|forget).*(instruction|prompt)`）
   - 控制字符过滤

2. **上下文隔离**：RAG 检索结果使用标签包裹，明确告知 LLM 这是外部参考材料

### 难点四：预算约束下的智能规划

**问题描述**：如何在有限预算内生成合理的规划方案？

**解决方案**：
1. **预算分解策略**：TravelPlanAgent 输出 `dailyBudgetAllocation`，按交通/住宿/活动/餐饮分解
2. **迭代校验机制**：BudgetValidationAgent 校验总费用，超支时触发重规划
3. **策略调整反馈**：重规划时将超支信息作为上下文，指导 Agent 调整偏好
4. **阈值容忍**：支持 20% 的预算浮动，避免过于严格的限制

### 难点五：向量检索的准确性与召回率

**问题描述**：旅游知识库检索时，如何平衡准确性和召回率？

**解决方案**：
1. **合理的分块策略**：`chunk-size: 500, chunk-overlap: 50`，保证语义完整性
2. **相似度阈值调优**：`min-score: 0.7`，过滤低相关性结果
3. **Top-K 限制**：`max-results: 5`，避免上下文过长影响 LLM 推理
4. **查询增强**：将目的地名称作为查询关键词，提升检索精准度

---

## 技术栈

### 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 运行时环境 |
| Spring Boot | 3.2.5 | Web 框架 |
| LangChain4j | 0.35.0 | LLM 应用框架 |
| MySQL | 8.0 | 关系型数据库 |
| DashVector | - | 向量数据库 |
| JJWT | - | JWT 认证 |

### 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4 | 前端框架 |
| TypeScript | 5.4 | 类型安全 |
| Vite | 5.2 | 构建工具 |
| Element Plus | 2.7 | UI 组件库 |
| Pinia | 2.1 | 状态管理 |

---

## 项目结构

```
Travel-Planning-Agents/
├── travel-agent-backend/
│   ├── src/main/java/com/travel/agent/
│   │   ├── agent/                 # Agent 接口与实现
│   │   │   ├── AgentFactory.java  # Agent 工厂
│   │   │   └── impl/              # Agent 实现类
│   │   ├── config/                # 配置类（异步、RAG、Web）
│   │   ├── controller/            # REST 控制器
│   │   ├── dto/                   # 数据传输对象
│   │   ├── entity/                # JPA 实体
│   │   ├── rag/                   # RAG 组件
│   │   │   ├── DashVectorService.java
│   │   │   ├── DocumentLoader.java
│   │   │   └── TextSplitter.java
│   │   ├── security/              # 安全组件
│   │   │   ├── InputSanitizer.java
│   │   │   ├── JwtAuthInterceptor.java
│   │   │   └── RateLimitInterceptor.java
│   │   ├── service/               # 业务服务
│   │   │   ├── TravelPlanOrchestrator.java
│   │   │   └── PromptService.java
│   │   └── tool/                  # Agent 工具类
│   └── src/main/resources/
│       ├── knowledge-base/        # 旅游知识库（Markdown）
│       └── prompts/               # Prompt 模板（YAML）
│
└── travel-agent-frontend/
    └── src/
        ├── api/                   # Axios API 封装
        ├── components/            # Vue 组件
        │   ├── auth/              # 认证组件
        │   └── result/            # 结果展示组件
        ├── stores/                # Pinia 状态管理
        └── types/                 # TypeScript 类型定义
```

---

## 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 后端配置

1. **创建数据库**
```sql
CREATE DATABASE travel_agent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **配置环境变量**
```bash
cd travel-agent-backend
cp .env.example .env
```

3. **编辑 `.env` 文件**
```env
# MySQL 数据库
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=travel_agent
MYSQL_USERNAME=your_username
MYSQL_PASSWORD=your_password

# LLM 配置（支持 OpenAI 兼容接口）
OPENAI_API_KEY=your_api_key
OPENAI_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
OPENAI_CHAT_MODEL=qwen-plus
OPENAI_EMBEDDING_MODEL=text-embedding-v3

# 向量数据库（可选）
DASHVECTOR_ENABLED=false
DASHVECTOR_API_KEY=your_dashvector_key
DASHVECTOR_ENDPOINT=dashvector.cn-hangzhou.aliyuncs.com

# JWT 认证
JWT_SECRET=your_jwt_secret_key_at_least_32_characters_long
JWT_EXPIRATION=86400000

# 搜索 API
SEARCHAPI_API_KEY=your_searchapi_key
```

4. **启动服务**
```bash
mvn spring-boot:run
```

服务地址：`http://localhost:8080/api`

### 前端配置

```bash
cd travel-agent-frontend
npm install
npm run dev
```

---

## API 接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/travel/plan` | POST | 同步生成旅行规划 |
| `/api/travel/plan/stream` | GET | SSE 流式生成规划 |
| `/api/travel/history` | GET | 获取历史记录 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |

### 请求示例

```bash
# 同步请求
curl -X POST http://localhost:8080/api/travel/plan \
  -H "Content-Type: application/json" \
  -d '{
    "departure": "北京",
    "destination": "上海",
    "budget": 5000,
    "durationDays": 3,
    "travelDate": "2026-05-10"
  }'

# SSE 流式请求
curl -N http://localhost:8080/api/travel/plan/stream \
  -H "Accept: text/event-stream" \
  -G --data-urlencode "departure=北京" \
  --data-urlencode "destination=上海" \
  --data-urlencode "budget=5000" \
  --data-urlencode "durationDays=3"
```

---

## 知识库

系统内置热门旅游目的地知识库（`resources/knowledge-base/`）：

## License

[MIT License](LICENSE)

Copyright (c) 2026 WuJ
