package com.lrk.service;

import com.lrk.config.ExternalMcpProps;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * stdio 分支：由客户端拉起本地子进程，用标准输入输出跑 JSON-RPC。
 *
 * <p>等价于 mcpServers 配置里的 {@code command + args + env}：
 * {@code npx -y 12306-mcp}。进程随应用启动按需拉起，随应用关闭一起结束。</p>
 */
@Service
public class StdioGateway extends Langchain4jMacGatewaySupport {

    public static final String TRANSPORT = "stdio";

    private static final Logger log = LoggerFactory.getLogger(StdioGateway.class);

    @Resource
    private ExternalMcpProps props;

    private final Object lock = new Object();

    private volatile McpClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    /**
     * stdio 没有 URL，展示实际执行的命令，报错时更容易定位。
     */
    @Override
    public String url() {
        return String.join(" ", props.getStdioCommand());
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
                        .command(props.getStdioCommand())
                        .environment(props.getStdioEnvironment())
                        .logEvents(props.isStdioLogEvents())
                        .build();

                DefaultMcpClient.Builder builder = DefaultMcpClient.builder()
                        .transport(transport)
                        .key("external-stdio-" + props.getServerName())
                        .clientName(props.getClientName())
                        .clientVersion(props.getClientVersion())
                        .initializationTimeout(props.getTimeout())
                        .toolExecutionTimeout(props.getTimeout())
                        .resourcesTimeout(props.getTimeout())
                        .promptsTimeout(props.getTimeout());
                if (StringUtils.hasText(props.getProtocolVersion())) {
                    builder.protocolVersion(props.getProtocolVersion());
                }

                client = builder.build();
                return client;
            } catch (Exception e) {
                throw new ExternalMcpException(TRANSPORT, url(),
                        "启动 stdio MCP 子进程失败：" + e.getMessage(), e);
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
