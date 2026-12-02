package com.lrk.service;

import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * stdio 分支：应用自己拉起 {@code npx -y 12306-mcp} 子进程，走标准输入输出通信。
 *
 * <p>对应 mcpServers 配置：
 * {@code {"command":"npx","args":["-y","12306-mcp"]}}。</p>
 */
@Service
public class StdioGateway extends Langchain4jMacGatewaySupport {

    public static final String TRANSPORT = "stdio";

    private static final Logger log = LoggerFactory.getLogger(StdioGateway.class);

    private final Object lock = new Object();

    private volatile McpClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    /** stdio 没有 URL，返回完整命令，方便在报错和 /info 里看出拉起了什么。 */
    @Override
    public String url() {
        return "npx -y 12306-mcp";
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
                StdioMcpTransport transport = StdioMcpTransport.builder()
                        .command(List.of("npx", "-y", "12306-mcp"))
                        .environment(Map.of())
                        .logEvents(false)
                        .build();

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
                        "启动 stdio 子进程失败：" + e.getMessage(), e);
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
                log.warn("关闭 stdio 客户端失败", e);
            }
        }
    }
}
