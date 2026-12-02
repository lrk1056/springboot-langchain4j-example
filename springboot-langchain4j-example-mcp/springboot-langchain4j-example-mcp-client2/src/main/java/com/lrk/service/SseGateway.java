package com.lrk.service;

import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.annotation.PreDestroy;
import lombok.extern.log4j.Log4j2;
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
        return "https://mcp-.api-inference.modelscope.net/sse";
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
                HttpClientSseClientTransport transport = HttpClientSseClientTransport
                        .builder(baseUri(url()))
                        .sseEndpoint("/sse")
                        .build();

                McpSyncClient created = McpClient.sync(transport)
                        .requestTimeout(Duration.ofSeconds(60))
                        .initializationTimeout(Duration.ofSeconds(60))
                        .clientInfo(new McpSchema.Implementation("springboot-langchain4j-example-mcp-client2", "1.0.0"))
                        .build();
                created.initialize();
                client = created;
                return created;
            } catch (Exception e) {
                throw new ExternalMcpException(TRANSPORT, "https://mcp-.api-inference.modelscope.net/sse", "连接外部 MCP 服务失败：" + e.getMessage(), e);
            }
        }
    }

    /**
     * SSE 地址通常写成 http://host:port/sse，SDK 的 builder 需要 baseUri + sseEndpoint，
     * 这里把结尾的 /sse 拆掉。
     */
    private String baseUri(String sseUrl) {
        String url = sseUrl == null ? "" : sseUrl.trim();
        int index = url.lastIndexOf("/sse");
        if (index > 0) {
            return url.substring(0, index);
        }
        return url;
    }

    @Override
    public List<ToolInfo> listTools() {
        return client().listTools().tools().stream()
                .map(tool -> new ToolInfo(tool.name(), tool.description(),
                        tool.inputSchema() == null ? Map.of() : tool.inputSchema()))
                .toList();
    }

    @Override
    public ToolCallResult callTool(String toolName, Map<String, Object> arguments) {
        McpSchema.CallToolResult result = client().callTool(
                new McpSchema.CallToolRequest(toolName, arguments == null ? Map.of() : arguments));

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
