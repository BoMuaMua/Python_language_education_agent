# Python 语言教育智能体（双环模型）

基于 LangChain4j + Spring Boot 4.0 构建的 Python 编程教育智能体后端，采用**双环教育模型**（内环：学生自主学习；外环：教师/Agent 干预），通过事件驱动架构实现学习过程的全链路记录与智能干预。

## 技术栈

| 组件 | 版本 | 说明 |
|---|---|---|
| Spring Boot | 4.0.0 | 应用框架 |
| Java | 17 | 运行时 |
| LangChain4j | 1.0.1 | LLM 集成框架 |
| MySQL | 8.x | 数据存储 |
| Maven | 3.x | 构建工具 |

## 项目结构

```
src/main/java/com/python_language_education_agent/
├── PythonLanguageEducationAgentApplication.java   # 启动类
├── entity/                                         # 数据实体
│   ├── User.java                                   # 用户（学生/教师）
│   ├── Course.java                                 # 课程
│   ├── CourseSection.java                          # 课程章节
│   ├── PythonChap.java                             # Python 章节
│   ├── SyntaxUnit.java                             # 语法单元（讲解卡/微任务/测试用例）
│   ├── LearningSession.java                        # 学习会话（上下文等级/失败计数）
│   ├── QuestionBank.java                           # 题库
│   ├── Practice.java                               # 练习题
│   ├── AnsweringSituationOfExercises.java          # 答题情境
│   ├── SandboxRun.java                             # 沙箱运行记录
│   ├── Eventlog.java                               # 事件日志（双环核心）
│   ├── InterventionPlan.java                       # 干预计划
│   ├── RiskChecklist.java                          # 风险清单
│   ├── EventType.java                              # 事件类型枚举
│   └── AgentRole.java                              # Agent 角色枚举
├── llm/                                            # AI 对话模块（独立包）
│   ├── config/
│   │   ├── AiConfig.java                           # 配置 POJO
│   │   ├── AiConfigLoader.java                     # 配置加载器（加密/解密/副本管理）
│   │   └── LlmConfig.java                          # ChatModel Bean 配置
│   ├── service/
│   │   ├── LlmService.java                         # 服务接口
│   │   └── impl/
│   │       └── LlmServiceImpl.java                 # 服务实现
│   └── controller/
│       ├── LlmController.java                      # 业务 LLM 接口
│       └── LlmTestController.java                  # 测试接口
└── src/main/resources/
    ├── application.yml                             # 应用配置（数据源）
    ├── schema.sql                                  # 建表脚本
    └── config/
        ├── ai-config.example.json                  # AI 配置示例（进仓库）
        ├── ai-config.json                          # AI 配置原件（不进仓库）
        └── ai-config.enc.json                      # 加密副本（不进仓库）
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.x
- MySQL 8.x

### 2. 数据库初始化

```bash
mysql -u <user> -p <database> < src/main/resources/schema.sql
```

### 3. AI 配置

复制示例文件并填入真实密钥：

```bash
cp config/ai-config.example.json config/ai-config.json
# 编辑 config/ai-config.json，填入 apiKey、apiBaseUrl、modelName
```

程序启动时会自动：
1. 读取 `config/ai-config.json`（原件）
2. AES-256-GCM 加密后生成 `config/ai-config.enc.json`（副本）
3. 后续重启从副本解密加载
4. 副本被删除时自动从原件重新加密

### 4. 启动服务

```bash
./mvnw spring-boot:run
```

## API 接口

### 测试接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/test/status` | 检查 LLM 配置状态 |
| POST | `/api/test/chat` | 测试对话（body: `{"message":"..."}`） |

### LLM 业务接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/llm/health` | 健康检查 |
| POST | `/api/llm/chat` | 对话 |
| POST | `/api/llm/chat-with-system` | 带系统提示的对话 |
| POST | `/api/llm/review-code` | 代码审查 |
| POST | `/api/llm/analyze-student` | 学生数据分析 |
| POST | `/api/llm/generate-lecture-card` | 生成讲解卡 |

## 双环模型

- **内环（学生侧）**：PLAN → EXECUTE → REVEAL → TUTOR → EVALUATE
- **外环（干预侧）**：EVENT_STREAM → RISK_SCORE → INSIGHT → INTERVENTION_PLAN

所有事件通过 `events` 表统一记录，支持回放与看板统计。

## 安全说明

- `config/ai-config.json`（真实密钥）和 `config/ai-config.enc.json`（加密副本）均不进仓库
- 只有 `config/ai-config.example.json`（无密钥示例）进仓库
- 加密方案：AES-256-GCM + PBKDF2 密钥派生（课程作业级别，生产环境请使用专业密钥管理）

## License

课程作业项目，仅供学习使用。
