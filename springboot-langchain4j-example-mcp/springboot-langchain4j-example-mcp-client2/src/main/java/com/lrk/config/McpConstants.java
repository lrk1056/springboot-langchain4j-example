package com.lrk.config;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * 外部 MCP 服务的连接参数，全部写死在这里，改地址或换服务直接改常量。
 *
 * <p>ModelScope 托管的地址要在「我的 MCP」部署后生成，形如
 * {@code https://mcp.api-inference.modelscope.net/{部署ID}/mcp}；
 * 本地复现时用 mcp-proxy 把 12306 server 暴露成下面两个端点。</p>
 */
public final class McpConstants {

    private McpConstants() {
    }

    /** 服务名，仅用于展示与日志。 */
    public static final String SERVER_NAME = "12306";

    /** Streamable HTTP 端点。 */
    public static final String STREAMABLE_URL = "http://127.0.0.1:18081/mcp";

    /** SSE 端点。 */
    public static final String SSE_URL = "http://127.0.0.1:18080/sse";

    /** 需要鉴权时填这里，非空时以 Authorization: Bearer 发送。 */
    public static final String TOKEN = "";

    /** 初始化、列工具、调工具、读资源的超时时间。 */
    public static final Duration TIMEOUT = Duration.ofSeconds(60);

    /** 协商的 MCP 协议版本。 */
    public static final String PROTOCOL_VERSION = "2025-06-18";

    public static final String CLIENT_NAME = "springboot-langchain4j-example-mcp-client2";

    public static final String CLIENT_VERSION = "1.0.0";

    /** stdio 方式的启动命令，等价于 mcpServers 里的 command + args。 */
    public static final List<String> STDIO_COMMAND = List.of("npx", "-y", "12306-mcp");

    /** 传给子进程的额外环境变量，等价于 mcpServers 里的 env。 */
    public static final Map<String, String> STDIO_ENVIRONMENT = Map.of();

    /** 是否把子进程的原始报文打进日志。 */
    public static final boolean STDIO_LOG_EVENTS = false;
}
