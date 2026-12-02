package com.lrk.mcp;

import com.lrk.dto.McpInvokeViews.ToolCallResult;
import com.lrk.dto.McpInvokeViews.ToolInfo;
import com.lrk.exception.ExternalMcpException;
import com.lrk.service.McpGateway;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SSE 分支：LangChain4j 1.24 已移除 HTTP+SSE 客户端传输（只剩 streamable HTTP / stdio / websocket），
 * 这里改用官方 MCP Java SDK 的 {@link HttpClientSseClientTransport}，
 * 对外仍然通过 {@link McpGateway} 暴露同一组方法，Controller 不需要区分实现。
 *
 * <p>地址直接写在这里，对应 mcpServers 配置：
 * {@code {"type":"sse","url":"https://mcp-.api-inference.modelscope.net/sse"}}。</p>
 */
@Service
public class SseGateway implements McpGateway {

    public static final String TRANSPORT = "sse";

    private final Object lock = new Object();

    private volatile McpSyncClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    private String url() {
        return "https://mcp.api-inference.modelscope.net/3458d2402b5c45/sse";
    }

    private McpSyncClient client() {
        McpSyncClient current = client;
        if (current != null) {
            return current;
        }
        synchronized (lock) {
            if (client != null) {
                return client;
            }
            try {
                // 建立 HTTP+SSE 客户端传输
                HttpClientSseClientTransport transport = HttpClientSseClientTransport
                        .builder(baseUri(url()))
                        .sseEndpoint(sseEndpoint(url()))
                        .build();

                // 创建 MCP 同步客户端
                McpSyncClient created = McpClient.sync(transport)
                        .requestTimeout(Duration.ofSeconds(60))
                        .initializationTimeout(Duration.ofSeconds(60))
                        .clientInfo(new McpSchema.Implementation("springboot-langchain4j-example-mcp-client2", "1.0.0"))
                        .build();
                created.initialize();
                client = created;
                return created;
            } catch (Exception e) {
                throw new ExternalMcpException(TRANSPORT, url(), "连接外部 MCP 服务失败：" + e.getMessage(), e);
            }
        }
    }

    // https://mcp.api-inference.modelscope.net/3458d2402b5c45/
    private String baseUri(String sseUrl) {
        String url = sseUrl.trim();
        return url.substring(0, url.lastIndexOf('/') + 1);
    }

    // sse
    private String sseEndpoint(String sseUrl) {
        String url = sseUrl.trim();
        return url.substring(url.lastIndexOf('/') + 1);
    }

    @Override
    public List<ToolInfo> listTools() {
        return client().listTools().tools().stream()
                .map(tool -> new ToolInfo(tool.name(), tool.description(), tool.inputSchema() == null ? Map.of() : tool.inputSchema()))
                .toList();
    }

    @Override
    public ToolCallResult callTool(String toolName, Map<String, Object> arguments) {
        McpSchema.CallToolResult result = client().callTool(new McpSchema.CallToolRequest(toolName, arguments == null ? Map.of() : arguments));

        String text = result.content() == null ? "" : result.content().stream()
                .map(content -> content instanceof McpSchema.TextContent textContent
                        ? textContent.text()
                        : String.valueOf(content))
                .collect(Collectors.joining("\n"));

        return new ToolCallResult(toolName, Boolean.TRUE.equals(result.isError()), text);
    }

    @PreDestroy
    public void close() {
        McpSyncClient current = client;
        if (current != null) {
            current.closeGracefully();
        }
    }
}
