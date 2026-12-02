package com.lrk.service;

import com.lrk.config.McpConstants;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * Streamable HTTP 分支：单端点 {@code /mcp}，按需把响应升级成事件流。
 *
 * <p>客户端在第一次调用时创建，外部服务不可达也不影响应用启动。</p>
 */
@Service
public class StreamableHttpGateway extends Langchain4jMacGatewaySupport {

    public static final String TRANSPORT = "streamable-http";

    private static final Logger log = LoggerFactory.getLogger(StreamableHttpGateway.class);

    private final Object lock = new Object();

    private volatile McpClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    @Override
    public String url() {
        return McpConstants.STREAMABLE_URL;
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
                StreamableHttpMcpTransport.Builder transportBuilder = StreamableHttpMcpTransport.builder()
                        .url(McpConstants.STREAMABLE_URL)
                        .timeout(McpConstants.TIMEOUT)
                        .logRequests(true)
                        .logResponses(true);
                if (StringUtils.hasText(McpConstants.TOKEN)) {
                    transportBuilder.customHeaders(Map.of("Authorization", "Bearer " + McpConstants.TOKEN));
                }

                DefaultMcpClient.Builder builder = DefaultMcpClient.builder()
                        .transport(transportBuilder.build())
                        .key("external-" + McpConstants.SERVER_NAME)
                        .clientName(McpConstants.CLIENT_NAME)
                        .clientVersion(McpConstants.CLIENT_VERSION)
                        .initializationTimeout(McpConstants.TIMEOUT)
                        .toolExecutionTimeout(McpConstants.TIMEOUT)
                        .resourcesTimeout(McpConstants.TIMEOUT)
                        .promptsTimeout(McpConstants.TIMEOUT);
                if (StringUtils.hasText(McpConstants.PROTOCOL_VERSION)) {
                    builder.protocolVersion(McpConstants.PROTOCOL_VERSION);
                }

                client = builder.build();
                return client;
            } catch (Exception e) {
                throw new ExternalMcpException(TRANSPORT, McpConstants.STREAMABLE_URL,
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
