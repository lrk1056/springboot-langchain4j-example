package com.lrk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * 外部 MCP 服务连接配置，对应 application.yaml 中的 {@code mcp.external.*}。
 *
 * <p>同一个服务通常同时暴露两种端点（ModelScope 托管地址形如
 * {@code https://mcp.api-inference.modelscope.net/{部署ID}/mcp} 与
 * {@code .../{部署ID}/sse}），这里分别配置，便于对照验证。</p>
 */
@Data
@ConfigurationProperties(prefix = "mcp.external")
public class ExternalMcpProps {

    /** 服务名，仅用于展示与日志。 */
    private String serverName = "12306";

    /** Streamable HTTP 端点，通常以 /mcp 结尾。 */
    private String streamableUrl = "http://127.0.0.1:18081/mcp";

    /** SSE 端点，通常以 /sse 结尾。 */
    private String sseUrl = "http://127.0.0.1:18080/sse";

    /** 需要鉴权的服务填这里，非空时以 Authorization: Bearer 发送。 */
    private String token = "";

    /**
     * stdio 方式的启动命令，等价于 mcpServers 配置里的 command + args。
     * 例如 npx + [-y, 12306-mcp]。
     */
    private List<String> stdioCommand = List.of("npx", "-y", "12306-mcp");

    /** 传给子进程的额外环境变量，等价于 mcpServers 配置里的 env。 */
    private Map<String, String> stdioEnvironment = Map.of();

    /** 是否把子进程的原始报文打到日志。 */
    private boolean stdioLogEvents = false;

    /** 初始化、列工具、调工具、读资源的超时时间。 */
    private Duration timeout = Duration.ofSeconds(60);

    /** 协商的 MCP 协议版本，留空则由客户端自动探测。 */
    private String protocolVersion = "2025-06-18";

    private String clientName = "springboot-langchain4j-example-mcp-client2";

    private String clientVersion = "1.0.0";
}
