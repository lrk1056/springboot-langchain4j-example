# Spring Boot × LangChain4j 示例集

这个仓库有 14 个可以单独跑起来的应用，把 LangChain4j 的常用能力各演示一遍：从一行 `main` 方法调模型，到 AiService、流式输出、提示词、结构化输出、会话记忆、工具调用、向量与 RAG，再到 MCP 三件套和多模态。

它们不是互不相干的代码堆。`aiservice`、`streamout`、`prompt`、`structured-output`、`chatmemory`、`tools` 这六个模块共用同一套 `ChatController` 和 `TravelAssistantService`，每往后一个模块只多一项能力。所以读的时候不必逐行重看，每节末尾讲「本模块增量」的部分才是重点。

- 课件正文：[docs/代码课件.md](docs/代码课件.md)
- 官方文档：[docs.langchain4j.dev](https://docs.langchain4j.dev/)
- 源码仓库：[github.com/langchain4j/langchain4j](https://github.com/langchain4j/langchain4j)

## 1. 环境与版本

| 项 | 版本或说明 |
| --- | --- |
| JDK | 21 |
| Spring Boot | 4.2.0（`spring-boot-starter-parent`） |
| LangChain4j | 1.24.1 |
| LangChain4j Spring Starter | 1.24.1-beta34（`*-spring-boot4-starter`） |
| MCP Java SDK | 2.2.0（仅 `mcp-client2` 的 SSE 分支使用） |
| 主力模型 | 阿里云百炼 `qwen3.7-plus`，走 OpenAI 兼容端点 |
| 本地模型 | Ollama `qwen3-vl:4b`（`http://localhost:11434`） |
| 向量模型 | `text-embedding-v4`，1024 维 |
| 向量库与记忆库 | Redis（向量检索需要 Redis Stack / RediSearch） |

## 2. 公共前提

这一节的内容全仓库通用，后面不再逐模块重复。

**密钥**：所有模块的模型调用都读环境变量 `AI_DASHSCOPE_API_KEY`，没设会直接启动失败。

```bash
export AI_DASHSCOPE_API_KEY=sk-xxxxxxxx
```

**模型地址**统一是 `https://dashscope.aliyuncs.com/compatible-mode/v1`，所以全部模块都用 `langchain4j-open-ai` 系列 starter。换厂商基本只改 `base-url` 和 `model-name` 两项。

**Bean 命名**由 starter 依 `application.yaml` 自动创建，`@AiService` 按名字注入：

| Bean | 对应配置节点 |
| --- | --- |
| `openAiChatModel` / `openAiStreamingChatModel` | `langchain4j.open-ai.chat-model` / `.streaming-chat-model` |
| `ollamaChatModel` / `ollamaStreamingChatModel` | `langchain4j.ollama.chat-model` / `.streaming-chat-model` |
| `openAiEmbeddingModel` | `langchain4j.open-ai.embedding-model` |

**AiService 有两种装配方式**。只有 `aiservice` 模块把两者并列演示，其余模块统一用注解式：

```java
// 编程式：在 @Configuration 里手写
AiServices.create(AssistantService.class, openAiChatModel);

// 声明式：接口加注解，推荐
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "openAiChatModel")
public interface Assistant2Service { String chat(String userMessage); }
```

`wiringMode = EXPLICIT` 表示手动指定模型。不写的话框架会按容器里的 ChatModel 自动装配，多模型共存时容易选错，所以示例一律显式声明。要做流式，把 `chatModel` 换成 `streamingChatModel`，返回类型写成 `Flux<String>`。

**启动**：各模块 `./mvnw spring-boot:run`，默认监听 8080，`mcp-client` 是 8081，`mcp-client2` 是 8082。同时跑多个模块要先改 `server.port`。

**调试**：`log-requests` 和 `log-responses` 打完整报文，`logging.level.dev.langchain4j: debug` 打框架内部过程。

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
| [springboot-langchain4j-example-mcp](springboot-langchain4j-example-mcp) | MCP 三件套 | server、client、client2 三个应用 | 自建服务、三种传输、AiService 流式问答 |
| [springboot-langchain4j-example-multimodality](springboot-langchain4j-example-multimodality) | 多模态图片理解 | `VisionAssistantService` | 图片走 `ImageContent` |

## 4. 各模块重点

### 4.1 java-langchain4j-example-hello：最小可运行调用

纯 Java 程序，没有 Spring 容器，跑 `HelloWorld.main` 即可。

`demo1` 用 `OpenAiChatModel.builder()` 指定 `apiKey`、`baseUrl`、`modelName`，`model.chat("你是谁?")` 一行拿到答案。`demo2` 只把地址换成 `http://localhost:11434/v1`、模型换成 `qwen3:4b`，就跑到了本地 Ollama。这说明 Ollama 同样提供 OpenAI 兼容端点，换模型约等于换地址和模型名，不需要另一套 SDK。

依赖只有 `langchain4j-open-ai` 和 `logback-classic`，适合拿它先确认密钥和网络通不通。

### 4.2 springboot-langchain4j-example-hello：交给 starter 装配

`application.yaml` 里一段 `langchain4j.open-ai.chat-model` 就把 `ChatModel` Bean 建好了，业务代码里一行 `new` 都不需要。

`ChatController` 注入的是接口 `ChatModel`，不是 `OpenAiChatModel`，以后换厂商不用改代码。唯一的接口是 `GET /chat?message=Hello`，其余 Spring Boot 模块都拿它当最小对照。

### 4.3 springboot-langchain4j-example-ollama：云和本地并存

yaml 里同时保留 `open-ai` 和 `ollama` 两段配置，容器中并存 `openAiChatModel` 与 `ollamaChatModel`。`GET /openAiChat` 和 `GET /ollamaChat` 分别走云端和本地，方便对比回答质量与响应延迟。

本地用 `qwen3-vl:4b`，跑之前先 `ollama pull qwen3-vl:4b`。这个模块的实际意义是离线或内网可用，而且业务代码不用动，只换注入的 Bean。

### 4.4 springboot-langchain4j-example-aiservice：调用像普通方法

`@AiService` 接口由框架生成实现，业务侧只写方法签名和注解，不再手工拼 `UserMessage`。

`AssistantService` 配 `AssistantConfig` 是编程式装配，需要动态参数或条件装配时用这个。`Assistant2Service` 是注解式装配，日常推荐。四个接口放在一起对照：`/openAiChat`、`/ollamaChat` 是裸模型，`/assistantServiceChat` 走编程式 AiService，`/assistant2ServiceChat` 走注解式 AiService。

### 4.5 springboot-langchain4j-example-streamout：流式输出

yaml 多了 `streaming-chat-model` 段，生成 `openAiStreamingChatModel` 和 `ollamaStreamingChatModel` 两个流式 Bean。`Assistant3Service` 返回 `Flux<String>`，依赖 `langchain4j-reactor` 和 `spring-boot-starter-webflux`。

Controller 必须写 `produces = "text/html;charset=utf-8"`，否则浏览器按 `text/plain` 处理会乱码。接口名 `/aiServiceFlaxChat` 是原样拼写，Flax 不是笔误。同一个 Controller 里既有一次性返回的接口，也有流式接口，可以在浏览器里直接感受「等很久然后整段出现」和「一个字一个字往外蹦」的差别。

### 4.6 springboot-langchain4j-example-prompt：提示词写在接口上

`TravelAssistantService` 用三个方法覆盖三种提示词写法。单参数时只加 `@SystemMessage`，参数自动当用户消息；需要指定位置时用 `@UserMessage("…{{it}}…")`，`{{it}}` 指代唯一入参；多参数用 `@V("destination")` 逐个命名，模板里按名取值。

接口是 `/travel/chat`、`/travel/analyze`、`/travel/plan`。注意 `MyTravelChatController` 里参数写死了示例值，调接口不用传参。提示词跟代码同源、受类型约束、能进版本库，比在 Controller 里拼字符串可控得多。

### 4.7 springboot-langchain4j-example-structured-output：返回对象而不是字符串

`TopicBooks` 是个 `record`，字段上的 `@Description` 会进入发给模型的 JSON Schema。`BookAssistantService.recommendBooks()` 声明返回 `TopicBooks`，框架负责让模型输出 JSON 再反序列化，调用方拿到的是强类型对象。

`GET /book/recommend` 直接返回 JSON，没有手工解析，也不用正则清洗。字段描述写得太笼统，模型就容易填错，这是结构化输出最常见的失败点。能定义出 POJO 的场景，比如表单填充、分类打标、实体抽取，都不该用字符串接。

### 4.8 springboot-langchain4j-example-chatmemory：会话记忆与隔离

三个对象协作：`RedisChatMemoryStore` 存消息，`ChatMemoryProvider` 按 `memoryId` 造记忆，`MessageWindowChatMemory` 负责窗口裁剪（`maxMessages = 20`）。`AssistantChatMemoryService.chat(@MemoryId String memoryId, @UserMessage String question)` 里的 `@MemoryId` 决定隔离粒度，同一个 id 才共享上下文。

接口 `/chatMemoryChat?memoryId=u1&question=...`，换不同 `memoryId` 反复调用就能验证互不串话。`ttl-seconds: 3600` 控制会话过期，防止 Redis 无限增长。

配置上有个坑：必须写 `langchain4j.community.redis.enabled: false`。这个 starter 只自动配置 Redis 向量库，本模块只用它的 `RedisChatMemoryStore`，不关掉会因缺少 `embedding-store` 配置而启动失败。

### 4.9 springboot-langchain4j-example-tools：工具调用

`WeatherTool` 用 `@Tool` 描述能力、`@P` 描述参数，这两段文字就是模型看到的说明书，写含糊了模型就乱传参。`WeatherAssistantService` 上 `tools = {"weatherTool"}` 完成绑定，SystemMessage 里明确「必须调用工具、不许编造数值」，这是压幻觉最有效的一招。

`GET /weather/chat` 的返回内容来自工具，不是模型想象。代码里注释掉了 `toolArgumentsErrorHandler` 和 `toolExecutionErrorHandler`，参数解析失败、工具抛异常时的兜底策略，生产环境应当补上。

本模块保留了记忆模块的全部代码，所以也能验证工具和记忆共存的情况。

### 4.10 springboot-langchain4j-example-embedding：向量与相似度

`SimpleEmController` 的 `/em` 打印向量维度和内容，`/em2` 手算欧氏距离，能直观看出「苹果和香蕉」比「苹果和天气」更近。`StoreEmController` 手工走完 `TextSegment`、`Embedding`、`EmbeddingStore.add`、`search` 全流程，先 `removeAll()` 清库，避免重复调用写进重复文档。

向量库由 `langchain4j.community.redis` 自动配置，`enabled: true`。`dimension` 要与模型维度一致（1024），`index-name` 和 `prefix` 要对齐检索范围。Redis 必须带 RediSearch 模块，普通 Redis 建不了向量索引。

### 4.11 springboot-langchain4j-example-rag：检索增强的最小闭环

四步管道，每一步都能替换：

1. 加载：`ClassPathDocumentLoader.loadDocuments("docs", new ApacheTikaDocumentParser())` 一次吃下 `docs/` 下的 md、txt、pdf、docx；
2. 切分：`DocumentSplitters.recursive(400, 50)`，400 字符一段、重叠 50，小文档的常用取值；
3. 入库：`EmbeddingStoreIngestor` 串起切分、向量化、写 Redis；
4. 检索：`EmbeddingStoreContentRetriever`，`maxResults = 2`、`minScore = 0.5`。

`RagService` 只多了一行 `contentRetriever = "embeddingStoreContentRetriever"`，检索结果就自动拼进提示词。在 LangChain4j 里 RAG 更像装配问题，而不是手写流程。

接口 `/addDocs` 入库、`/search` 提问，问题写死在代码里，注释里留了 md 和 pdf 两种问法。`max-segments-per-batch: 10` 是因为厂商对单次向量化条数有限制，批量入库必须拆批。`minScore` 是最常用的效果旋钮，调高检索不到，调低会把无关段落塞进上下文。

### 4.12 springboot-langchain4j-example-mcp：协议三件套

**server**（`springboot-langchain4j-example-mcp-server`，8080）

直接用 `langchain4j-community-mcp-server` 的 `McpServer`，没用 starter。原因是 starter 只支持 STDIO，而且 stdin 一关会连带停掉整个 Web 应用。

`McpServerConfig` 一次注册三类能力：7 个工具方法（`WeatherTool` 1 个、`CalculatorTool` 4 个、`TimeTool` 1 个、`OrderTool` 1 个），1 个资源类提供 3 个 URI（`config://app/info`、`weather://cities`、`docs://mcp/usage`），2 个提示词模板（`weather-report`、`order-followup`）。

传输层是无状态 Streamable HTTP：`McpHttpHandler` 处理 JSON-RPC，`McpController` 把它挂到 `POST /mcp`，非 POST 请求返回 405。`McpHttpHandler` 默认拒绝带 `Origin` 的浏览器请求，这是 DNS rebinding 防护，验证时用 curl 或 MCP 客户端，别直接开浏览器。

`/weather/chat` 是不经协议的本地 AiService 调用，用来和客户端侧对照。用 curl 验证：

```bash
curl -s http://localhost:8080/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list"}'
```

**client**（`springboot-langchain4j-example-mcp-client`，8081）

三层各管一段：`StreamableHttpMcpTransport` 负责收发，`DefaultMcpClient` 处理 initialize、tools、resources、prompts 的协议语义，`McpToolProvider` 把远端工具接进 AiService。

`McpClient` 在应用启动时就完成 initialize，所以必须先启 server 再启 client。`protocol-version: 2025-11-25` 是因为服务端基于 2025-06-18 实现，走 legacy 流程兼容性最好；留空则由客户端自己探测。

`McpAssistantService` 用 `AiServices.builder()` 编程式装配，加了双重检查锁做成单例，避免每次请求重建 AiService。调试端点可以直接看到协议原始结果：

| 接口 | 作用 |
| --- | --- |
| `GET /mcp/health` | ping 服务端 |
| `GET /mcp/tools` | tools/list，带参数 schema |
| `POST /mcp/tools/{toolName}` | tools/call，body 为参数 JSON |
| `GET /mcp/resources`、`GET /mcp/resources/read?uri=` | resources/list、resources/read |
| `GET /mcp/prompts`、`POST /mcp/prompts/{name}` | prompts/list、prompts/get |
| `GET /mcp/chat?message=` | 模型自动选择并调用远端工具 |

`McpExceptionHandler` 把 JSON-RPC 错误码映射成 HTTP 状态，`-32600` 和 `-32602` 转 400，`-32002` 和 `-32601` 转 404，其余转 502。连不上服务端时返回 503，并提示先启 server。

**client2**（`springboot-langchain4j-example-mcp-client2`，8082）

接的是第三方服务，不是自己写的 server：ModelScope 上的 `12306`（[mcp/servers/A15570082312/12306](https://modelscope.cn/mcp/servers/A15570082312/12306)）。重点不在聊天，而在**同一套 Controller 分别验证 streamable HTTP、SSE、stdio 三种传输**。

三种传输的实现分工：

| 传输 | 客户端 | 连接方式 |
| --- | --- | --- |
| streamable-http | LangChain4j `StreamableHttpMcpTransport` | 单端点 `/mcp`，响应按需升级为事件流 |
| sse | 官方 MCP SDK `HttpClientSseClientTransport` | `GET /sse` 建长连接，POST 发消息 |
| stdio | LangChain4j `StdioMcpTransport` | 拉起本地子进程，走标准输入输出 |

SSE 这一格需要解释：LangChain4j 1.24 的 `langchain4j-mcp` 已经删掉了 HTTP+SSE 客户端传输（`HttpMcpTransport` 在 1.19.0-beta29 被移除，1.18.1-beta28 是最后一个带它的版本），只剩 streamable HTTP、stdio、websocket 三种，所以这条链路改用官方 SDK。

连接参数没有配置类，也没有配置文件，直接写在各自的 Gateway 里，和 mcpServers 的写法一一对应：

| mcpServers 写法 | 代码位置 |
| --- | --- |
| `{"command":"npx","args":["-y","12306-mcp"]}` | `StdioGateway` 的 `List.of("npx", "-y", "12306-mcp")` |
| `{"type":"sse","url":"https://mcp.api-inference.modelscope.net/3458d2402b5c45/sse"}` | `SseGateway.url()` |
| `{"type":"streamable_http","url":"https://mcp.api-inference.modelscope.net/3458d2402b5c45/mcp"}` | `StreamableHttpGateway.url()` |

三个分支都是 `url()` 里返回字面量，`mcpClient()` 里用同一个字面量建传输，超时、客户端名、协议版本也都就近写成 60 秒、`springboot-langchain4j-example-mcp-client2`、`2025-06-18`。`application.yaml` 剩端口和日志级别。

两个 HTTP 地址是 ModelScope 上真实部署的实例，路径里的 `3458d2402b5c45` 是部署 ID，换实例时替换这一段即可。

SSE 这里踩过一个坑值得记一下：官方 SDK 用 `baseUri.resolve(sseEndpoint)` 拼地址，如果 `baseUri` 不以 `/` 结尾，`resolve("/sse")` 会把最后一段替换掉，`.../3458d2402b5c45` 变成 `https://host/sse`，ModelScope 返回 404 `record not found`。所以 `SseGateway` 把 base 补成 `.../3458d2402b5c45/`，endpoint 用相对写法 `sse`。服务端返回的 `event: endpoint` 是根路径 `/messages/?session_id=...`，按绝对路径解析正好落在网关根上，这个不用改。

进程由应用按需拉起、随应用关闭一起结束，不需要事先暴露任何端点。

三套客户端被藏在同一个 `McpGateway` 接口后面（只声明 `listTools`、`callTool` 两个方法），Controller 只认 `{transport}` 路径参数，因此调用方看到的返回结构完全一致：

| 接口 | 作用 |
| --- | --- |
| `GET /mcp2/{transport}/tools` | tools/list，带参数 schema |
| `POST /mcp2/{transport}/tools/{toolName}` | tools/call，body 为参数 JSON |
| `GET /mcp2/{transport}/chat?message=` | AiService 流式问答，返回 text/event-stream |

直接操作工具的只有前两个，第三个把工具交给模型。健康检查、资源、提示词在 server 端一侧已经由 mcp-client 那个模块演示过，这里不重复。

`{transport}` 取 `streamable-http`（简写 `streamable`）、`sse` 或 `stdio`。

客户端是懒加载的：第一次调用才建连，外部服务连不上也不影响应用启动，失败会返回 503 并带上实际使用的地址（stdio 返回的是完整命令）。需要鉴权时在对应 Gateway 的传输构建里加一行 `Authorization: Bearer` 头即可。

ModelScope 的托管地址要在「我的 MCP」里部署该服务后生成，形如 `https://mcp.api-inference.modelscope.net/{部署ID}/mcp` 与 `.../{部署ID}/sse`，直接拼服务 ID 会得到 `record not found`。没有部署实例时，可以在本地用 mcp-proxy 把 12306 server 暴露成两个端点，再把 Gateway 里的 `url()` 临时改成 `http://127.0.0.1:18080/sse`、`http://127.0.0.1:18081/mcp`：

```bash
uvx mcp-proxy --transport sse --port 18080 -- npx -y 12306-mcp
uvx mcp-proxy --transport streamablehttp --port 18081 -- npx -y 12306-mcp
```

三条链路都实测过：`tools/list` 各返回 8 个工具，`get-current-date` 都是 `2026-12-02`。

**AiService 流式问答**

模型、工具、传输串起来就是这一层：

| 文件 | 作用 |
| --- | --- |
| `TicketAssistant` | 父接口，`@SystemMessage` 写查票流程，方法返回 `TokenStream` |
| `Stdio/Sse/StreamableTicketAssistant` | 三个 `@AiService` 接口，只差 `tools` 指向哪份工具 |
| `RailwayTools` | 三个 `@Tool` 方法，内部转给 `gateway.callTool(...)`，参数名对齐 12306 的 schema |
| `ToolsConfig` | 给三条传输各注册一份 `RailwayTools` |
| `AiChatService` | 按 `{transport}` 从容器里挑对应的 assistant |

接口本身很短，换传输只改一个属性：

```java
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "openAiStreamingChatModel",
        tools = "stdioTicketTools")
public interface StdioTicketAssistant extends TicketAssistant {
}
```

模型不写代码，`application.yaml` 里的 `langchain4j.open-ai.chat-model` 和 `streaming-chat-model` 会装配出 `openAiChatModel`、`openAiStreamingChatModel` 两个 bean，注解里按名字引用就行。

```bash
export AI_DASHSCOPE_API_KEY=sk-xxx
curl -N "http://127.0.0.1:8082/mcp2/stdio/chat?message=北京到郑州的高铁票有多少车次"
```

返回 `text/event-stream`，每个 token 一条 `data:`，工具调用的中间轮次不会出现在输出里。实测 stdio 答 25 条记录（折算 24 趟），sse 答 24 趟，都解释了 G1587 分停郑州东和郑州。

`api-key` 写的是 `${AI_DASHSCOPE_API_KEY}`，没设这个变量应用启动就会失败；想允许无密钥启动就改成 `${AI_DASHSCOPE_API_KEY:}`。streamable 这条链路当前上游返回 401，ModelScope 对它的 `/mcp` 端点要鉴权，`sse` 和 `stdio` 不受影响。

### 4.13 springboot-langchain4j-example-multimodality：图片理解

`ImageContent.from(base64, "image/png")` 把本地图片转成消息内容，`VisionAssistantService.analyze(@UserMessage String question, @UserMessage ImageContent image)` 两个参数都按用户消息发出。接口 `GET /image`，图片来自 classpath 的 `docs/img.png`。

模型得支持视觉，云端 `qwen3.7-plus` 和本地 `qwen3-vl:4b` 都行，换成纯文本模型会直接报错。

有个已知限制：`ClassPathResource.getFile()` 在 IDE 里能用，打成 jar 后 classpath 资源不是文件系统路径，会抛异常。工程化时改成 `getInputStream()`。

## 5. 建议学习路线

| 阶段 | 模块 | 目标 |
| --- | --- | --- |
| 1. 打通调用 | java-hello、springboot-hello、ollama | 确认密钥、网络、本地模型可用 |
| 2. 抽象调用 | aiservice、streamout | 会用 `@AiService`，理解阻塞与流式 |
| 3. 控制输出 | prompt、structured-output | 提示词可控，输出可解析 |
| 4. 上下文与外部能力 | chatmemory、tools | 多轮会话隔离，模型能查真实数据 |
| 5. 私有知识 | embedding、rag | 向量检索与最小 RAG 闭环 |
| 6. 能力复用 | mcp | 自建服务、三种传输接外部服务 |
| 7. 输入扩展 | multimodality | 图文混合输入 |

依赖顺序：`chatmemory`、`tools`、`embedding`、`rag` 需要先有 Redis 和 RediSearch；`mcp-client` 要先启 server；`mcp-client2` 的 streamable 与 sse 要先有可用端点，stdio 只要求本机有 `npx`；`ollama` 相关模块要先 `ollama pull`。

## 6. 运行与排错

```bash
# 单模块
cd springboot-langchain4j-example-rag && ./mvnw spring-boot:run

# MCP 自建双端，开两个终端
cd springboot-langchain4j-example-mcp/springboot-langchain4j-example-mcp-server && ./mvnw spring-boot:run
cd springboot-langchain4j-example-mcp/springboot-langchain4j-example-mcp-client && ./mvnw spring-boot:run

# MCP 外部服务，streamable 与 sse 先起端点，stdio 不用
uvx mcp-proxy --transport sse --port 18080 -- npx -y 12306-mcp
uvx mcp-proxy --transport streamablehttp --port 18081 -- npx -y 12306-mcp
cd springboot-langchain4j-example-mcp/springboot-langchain4j-example-mcp-client2 && ./mvnw spring-boot:run
curl http://127.0.0.1:8082/mcp2/stdio/tools
curl http://127.0.0.1:8082/mcp2/streamable-http/tools
curl http://127.0.0.1:8082/mcp2/sse/tools
```

| 现象 | 原因与处理 |
| --- | --- |
| 启动报缺少 `api-key` | 没设 `AI_DASHSCOPE_API_KEY` |
| `NoSuchMethodError: UnifiedJedis` | Boot 4.2 默认管 jedis 8.x，`langchain4j-community-redis` 基于 7.5.3 编译。相关模块已用 `<jedis.version>7.5.3</jedis.version>` 覆盖，新建模块别忘了 |
| Redis 向量库启动失败 | starter 会自动配置 `EmbeddingStore`，只做聊天记忆的模块要设 `langchain4j.community.redis.enabled: false` |
| 建索引报错或检索恒为空 | Redis 缺 RediSearch，需换 Redis Stack；再核对 `dimension`、`index-name`、`prefix` |
| `Port 8080 already in use` | 各模块默认同端口，同时跑要改 `server.port`，mcp-client 用 8081，mcp-client2 用 8082 |
| mcp-client 启动失败 | 没先启 server，或 `mcp.server.url` 没指向 `/mcp` 端点 |
| 浏览器直连 `/mcp` 被拒 | `McpHttpHandler` 的 DNS rebinding 防护，改用 curl 或 MCP 客户端 |
| 流式接口中文乱码 | `produces` 没写 `charset=utf-8` |
| 结构化输出字段缺失 | `@Description` 太笼统，模型不知道该怎么填 |
| mcp-client2 报 `record not found` | ModelScope 托管地址要部署后生成，不能直接拼服务 ID |
| mcp-client2 报 `MCP_SERVER_UNREACHABLE` | 返回体里的 `url` 就是实际请求地址，改对应 Gateway 的 `url()`；ModelScope 托管地址要带部署 ID，stdio 还要确认 `npx` 在 PATH、包能下载 |

## 7. 课件与作者

- 课件正文：[docs/代码课件.md](docs/代码课件.md)。组件原理、源码片段、Redis `FT.SEARCH` 命令、MCP 协议逐条解读都在里面，这份 README 只做目录和要点索引。
- 外部参考：[LangChain4j 官方文档](https://docs.langchain4j.dev/)、[langchain4j-examples](https://github.com/langchain4j/langchain4j-examples)
- 作者：刘仁奎
