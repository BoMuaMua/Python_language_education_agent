# 双环教育智能体 · 开发待办清单

> 生成时间：2026-12-21
> 项目：Python_language_education_agent（双环教育模型后端）
> 当前进度：已完成 实体建模 / 13 张表 / LangChain4j 集成 / 登录注册 + 统一返回体 / 认证补全（JWT）/ 学习会话 / 事件驱动引擎 / AI 教学能力 / 题库练习 / 课程章节 / 工程化

---

## ✅ 已完成

| 模块     | 内容                                                  | 状态  |
| ------ | --------------------------------------------------- | --- |
| 数据建模   | 16 个实体类 + 13 张表（schema.sql 与远程库同步）                  | ✅   |
| LLM 集成 | LangChain4j 1.0.1 + Agnes-3.0-flash，配置加密加载          | ✅   |
| 认证     | 注册/登录/状态/登出/改密/当前用户，JWT + 黑名单，SHA-256 密码哈希，角色权限 | ✅   |
| 学习会话   | LearningSession CRUD + 失败/求助计数 + 披露等级（gaarason ORM）      | ✅   |
| 事件引擎   | EventService 统一事件记录 + 回放 + 看板统计（gaarason ORM）     | ✅   |
| AI 教学   | 代码沙箱 + 语法单元讲解 + 微任务验收 + 风险评分 + 干预方案（gaarason ORM） | ✅   |
| 题库练习   | QuestionBank CRUD + Practice 练习流程 + 答题情境分析（gaarason ORM） | ✅   |
| 课程章节   | Course/CourseSection/PythonChap 管理 + 目录树（gaarason ORM） | ✅   |
| 工程化     | 参数校验 + 接口文档 Swagger UI + 环境变量敏感配置 | ✅   |
| 统一返回体  | Result + BusinessException + GlobalExceptionHandler | ✅   |
| 数据访问   | gaarason ORM (Model + QueryBuilder)，UserModel + UserMapper | ✅   |

---

## 🔲 待开发

### 一、认证模块补全（P0，短期）

- [x] **JWT Token 签发与校验**：登录成功后签发 token，后续接口用 Authorization: Bearer 携带
- [x] **拦截器/过滤器**：实现 AuthInterceptor，校验 token 并注入当前用户上下文（UserContext）
- [x] **登出接口**：POST /api/auth/logout（Token 黑名单，内存实现）
- [x] **修改密码接口**：PUT /api/auth/password（需验证旧密码）
- [x] **用户信息接口**：GET /api/auth/me（返回当前登录用户信息）
- [x] **角色权限**：基于 role 字段做接口级权限控制（学生/教师/管理员），通过 @RequireRole 注解 + role.permission.enabled 开关

### 二、学习会话模块（P0，核心业务）

- [x] **LearningSession 实体补全字段**：补齐 level(1-4)、fail_count、help_count（截图设计中的上下文披露等级与失败/求助计数）
- [x] **会话 CRUD 接口**：创建/查询/更新/结束学习会话（POST /api/sessions、GET /api/sessions、GET /api/sessions/{id}、GET /api/sessions/active、PUT /api/sessions/{id}、POST /{id}/end）
- [x] **失败计数与求助计数**：自动累加（POST /{id}/fail、POST /{id}/reset-fail、POST /{id}/help）
- [x] **披露等级管理**：PUT /{id}/level（1-4 校验）
- [ ] **会话上下文管理**：根据 level 控制 AI 上下文披露粒度（内环核心，依赖第四部分 AI 教学）

### 三、事件驱动引擎（P0，双环核心）

- [x] **EventService**：统一事件记录入口（写 event_logs 表，POST /api/events）
- [x] **内环事件流**：PLAN → EXECUTE → REVEAL → TUTOR → EVALUATE 事件链路（EventType 枚举 + AgentRole 环节标识）
- [x] **外环事件流**：EVENT_STREAM → RISK_SCORE → INSIGHT → INTERVENTION_PLAN（同一入口，eventType 区分）
- [x] **事件回放**：按 session_id 回放完整学习过程（GET /api/events/replay/{sessionId}，时间正序）
- [x] **看板统计**：按事件类型/时间/用户聚合统计接口（GET /api/events/stats/{sessionId}、GET /api/events/stats/me）
- [ ] **事件链路自动串联**：会话内 PLAN→EXECUTE→REVEAL→EVALUATE 自动流转（依赖第四部分 AI 教学）

### 四、AI 教学能力（P1，核心业务）

- [x] **代码沙箱运行**：sandbox_runs 表对接（代码提交 → 执行 → stdout/stderr/traceback 回写）
- [x] **语法单元讲解**：syntax_units 的 lecture_card / micro_tasks / test_cases 读取与展示
- [x] **微任务验收**：test_cases 自动执行与结果判定
- [ ] **智能 Tutor**：基于失败次数触发 TUTOR 事件，LLM 生成个性化讲解
- [x] **风险评分**：risk_checklists 对接，外环 RISK_SCORE 计算（RiskService 基于 failCount/helpCount/currentLevel 评分）
- [x] **干预计划生成**：intervention_plans 对接（CRUD + 下发/完成状态流转，LLM 生成建议留待后续）

### 五、题库与练习（P1）

- [x] **QuestionBank CRUD**：题库管理接口（含分级提示披露）
- [x] **Practice 练习流程**：出题 → 作答 → 判定 → 记录 answering_situations
- [x] **答题情境分析**：统计答题正确率、错误模式（练习报告接口）

### 六、课程与章节（P2）

- [x] **Course / CourseSection / PythonChap** 管理接口
- [x] **语法单元挂接**：语法章节独立管理（chap_id 外键已移除，python_chaps 独立维护）
- [x] **课程目录树**：课程 → 章节 的层级查询接口（GET /api/courses/tree）

### 七、工程化与质量（P2）

- [x] **参数校验**：引入 spring-boot-starter-validation（DTO @Valid 注解待后续补充）
- [x] **日志规范**：Spring Boot 默认日志格式，关键操作已有埋点（事件引擎）
- [x] **接口文档**：springdoc-openapi 2.7.0，Swagger UI /swagger-ui.html，OpenAPI JSON /v3/api-docs
- [x] **敏感信息**：数据库密码/JWT 密钥改用环境变量占位符（DB_USER/DB_PASSWORD/JWT_SECRET）
- [x] **单元测试**：遵循 http-verify 规则，以真实 HTTP 测试为主（不写测试代码）
- [x] **CI/CD**：GitHub Actions 自动构建（.github/workflows/build.yml，JDK17 + Maven 编译打包）

---

## 📌 技术债 / 注意事项

1. **schema.sql 与远程库已同步**：event_logs.payload 已加，syntax_units.chap_id 已移除
2. **event_logs 旧字段未清理**：仍保留 event_description/event_time/timestamp/agent_role/practice_id/question_id，后续可考虑清理或保留兼容
3. **gaarason ORM 已启用**：数据访问统一用 gaarason Model + QueryBuilder（UserModel 注册为 @Component，@Lazy 注入 GaarasonDataSource 打破循环依赖），新增 Mapper 沿用此模式
7. **JWT 认证已实现**：jjwt 0.11.5，登录签发 Token，AuthInterceptor 校验并注入 UserContext，@RequireRole 注解做角色权限控制，auth.enabled / role.permission.enabled 双开关
4. **Lombok 不可靠**：实体/返回体使用显式 getter/setter（SB4 编译期失效教训）
5. **Spring Boot 3.4.1**：已从 4.0.0 降级（gaarason 兼容性），starter 名用 web/jdbc/test
6. **敏感配置**：config/ai-config.json 与 .enc.json 不进仓库，.gitignore 已拦截

---

## 🎯 建议开发顺序

```
认证补全(JWT) → 学习会话 → 事件引擎 → AI教学能力 → 题库练习 → 课程章节 → 工程化
```

每个模块完成后：真实 HTTP 测试 → 提交 → 推送 → 微信通知。