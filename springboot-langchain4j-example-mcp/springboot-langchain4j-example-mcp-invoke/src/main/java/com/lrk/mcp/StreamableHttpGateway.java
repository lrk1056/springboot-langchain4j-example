package com.lrk.mcp;

import com.lrk.exception.ExternalMcpException;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import jakarta.annotation.PreDestroy;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Streamable HTTP 分支：单端点 {@code /mcp}，按需把响应升级成事件流。
 *
 * <p>地址直接写在这里，对应 mcpServers 配置：
 * {@code {"type":"streamable_http","url":"https://mcp.api-inference.modelscope.net/mcp"}}。</p>
 */
@Log4j2
@Service
public class StreamableHttpGateway extends Langchain4jMacGatewaySupport {

    public static final String TRANSPORT = "streamable-http";

    private final Object lock = new Object();

    private volatile McpClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    private String url() {
        return "https://mcp.api-inference.modelscope.net/3458d2402b5c45/mcp";
    }

    @Override
    protected McpClient mcpClient() {
        McpClient current = client;
        if (current != null) {
            return current;
        }
        synchronized (lock) {
            if (client != null) {
                return client;
            }
            try {
                // 创建 Streamable + HTTP 传输层
                StreamableHttpMcpTransport transport = StreamableHttpMcpTransport.builder()
                        .url(url())
                        .timeout(Duration.ofSeconds(60))
                        .logRequests(true)
                        .logResponses(true)
                        .build();

                // 创建 MCP 客户端
                client = DefaultMcpClient.builder()
                        .transport(transport)
                        .key("external-12306")
                        .clientName("springboot-langchain4j-example-mcp-client2")
                        .clientVersion("1.0.0")
                        .protocolVersion("2025-06-18")
                        .initializationTimeout(Duration.ofSeconds(60))
                        .toolExecutionTimeout(Duration.ofSeconds(60))
                        .resourcesTimeout(Duration.ofSeconds(60))
                        .promptsTimeout(Duration.ofSeconds(60))
                        .build();
                return client;
            } catch (Exception e) {
                throw new ExternalMcpException(TRANSPORT, url(),
                        "连接外部 MCP 服务失败：" + e.getMessage(), e);
            }
        }
    }

    @PreDestroy
    public void close() {
        McpClient current = client;
        if (current != null) {
            try {
                current.close();
            } catch (Exception e) {
                log.warn("关闭 streamable-http 客户端失败", e);
            }
        }
    }
}
