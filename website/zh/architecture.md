# 架构

![PinkOS 分层架构](/images/architecture.svg)

PinkOS 分为接入层、Agent 与引擎层、共享能力层和基础层。CLI、REST 与调度器统一进入 `AgentService`；同步 `ReActLoop` 调度显式 Provider Map、MemoryService 与受白名单沙箱保护的工具；Session、`tool_invocations` 和 `llm_calls` 落入 SQLite。

## 不可协商边界

- JDK 21，不降级
- 同步执行，不引入响应式或异步框架
- ReAct Loop 自实现，禁用 Spring AI 自动工具执行
- Provider 按名称显式映射
- 文件、Shell、HTTP 操作先过白名单沙箱
- 敏感配置仅从环境变量注入
