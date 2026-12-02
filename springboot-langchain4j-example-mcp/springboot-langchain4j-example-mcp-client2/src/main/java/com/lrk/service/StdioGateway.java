package com.lrk.service;

import com.lrk.config.McpConstants;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * stdio 分支：应用自己拉起 {@code npx -y 12306-mcp} 子进程，走标准输入输出通信。
 *
 * <p>对应 mcpServers 配置里的 command、args、env。子进程随应用关闭一起结束。</p>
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
        return String.join(" ", McpConstants.STDIO_COMMAND);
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
                        .command(McpConstants.STDIO_COMMAND)
                        .environment(McpConstants.STDIO_ENVIRONMENT)
                        .logEvents(McpConstants.STDIO_LOG_EVENTS)
                        .build();

                DefaultMcpClient.Builder builder = DefaultMcpClient.builder()
                        .transport(transport)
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
