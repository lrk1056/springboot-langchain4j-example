# Spring Boot × LangChain4j 示例集

- 课件正文：[docs/代码课件.md](docs/代码课件.md)
- 官方文档：[docs.langchain4j.dev](https://docs.langchain4j.dev/)
- 源码仓库：[github.com/langchain4j/langchain4j](https://github.com/langchain4j/langchain4j)
- 课件正文：[docs/代码课件.md](docs/代码课件.md)。
- 外部参考：[LangChain4j 官方文档](https://docs.langchain4j.dev/)、[langchain4j-examples](https://github.com/langchain4j/langchain4j-examples)
- 作者：刘仁奎

## 1. 环境与版本

| 项 | 版本或说明 |
| --- | --- |
| JDK | 21 |
| Spring Boot | 4.2.0（`spring-boot-starter-parent`） |
| LangChain4j | 1.24.1 |
| LangChain4j Spring Starter | 1.24.1-beta34（`*-spring-boot4-starter`） |
| MCP Java SDK | 2.2.0（仅 `mcp-invoke` 的 SSE 分支使用） |
| 主力模型 | 阿里云百炼 `qwen3.7-plus`，走 OpenAI 兼容端点 |
| 本地模型 | Ollama `qwen3-vl:4b`（`http://localhost:11434`） |
| 向量模型 | `text-embedding-v4`，1024 维 |
| 向量库与记忆库 | Redis（向量检索需要 Redis Stack / RediSearch） |

## 2. 公共前提

**密钥**：所有模块的模型调用都读环境变量 `AI_DASHSCOPE_API_KEY`，没设会直接启动失败。

```bash
export AI_DASHSCOPE_API_KEY=sk-xxxxxxxx
```

## 3. 模块总览

| 模块 | 主题 | 关键类 | 本模块增量 |
| --- | --- | --- | --- |
| [java-langchain4j-example-hello](java-langchain4j-example-hello) | 纯 Java 调用 | `HelloWorld` | 不依赖 Spring，直接 `build()` 模型 |
| [springboot-langchain4j-example-hello](springboot-langchain4j-example-hello) | Spring Boot 自动装配 | `ChatController` | starter 按 yaml 生成模型 Bean |
| [springboot-langchain4j-example-ollama](springboot-langchain4j-example-ollama) | 本地模型 | `ChatController` | 同一应用并存云端与本地两个 Bean |
| [springboot-langchain4j-example-aiservice](springboot-langchain4j-example-aiservice) | AiService 抽象 | `AssistantConfig`、`Assistant2Service` | 两种装配方式并列 |
| [springboot-langchain4j-example-streamout](springboot-langchain4j-example-streamout) | 流式输出 | `Assistant3Service` | 流式模型 Bean 与 `Flux<String>` |
| [springboot-langchain4j-example-prompt](springboot-langchain4j-example-prompt) | 提示词工程 | `TravelAssistantService` | `@SystemMessage`、`@UserMessage`、`@V` |
| [springboot-langchain4j-example-structured-output](springboot-langchain4j-example-structured-output) | 结构化输出 | `TopicBooks`、`BookAssistantService` | 返回类型即契约 |
| [springboot-langchain4j-example-chatmemory](springboot-langchain4j-example-chatmemory) | 会话记忆 | `AssistantChatMemoryService` | Redis 持久化与 `@MemoryId` 隔离 |
| [springboot-langchain4j-example-tools](springboot-langchain4j-example-tools) | 工具调用 | `WeatherTool`、`WeatherAssistantService` | `@Tool` 与 `tools = {...}` |
| [springboot-langchain4j-example-embedding](springboot-langchain4j-example-embedding) | 向量基础 | `SimpleEmController`、`StoreEmController` | 向量生成、距离计算、Redis 向量库 |
| [springboot-langchain4j-example-rag](springboot-langchain4j-example-rag) | RAG | `RagController`、`RagService` | 解析、切分、入库、检索增强 |
| [springboot-langchain4j-example-mcp](springboot-langchain4j-example-mcp) | MCP 三件套 | server、client、invock 三个应用 | 自建 mcp 服务和 mcp客户端互相调用、invoke 独立包含三种传输模式和 AiService 流式问答 |
| [springboot-langchain4j-example-multimodality](springboot-langchain4j-example-multimodality) | 多模态图片理解 | `VisionAssistantService` | 图片走 `ImageContent` |
