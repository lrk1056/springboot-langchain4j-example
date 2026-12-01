package com.lrk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * MCP 客户端连接配置，对应 application.yaml 中的 {@code mcp.server.*}。
 */
@Data
@ConfigurationProperties(prefix = "mcp.server")
public class McpClientProp {

    /** MCP 服务端 Streamable HTTP 端点。 */
    private String url = "http://localhost:8080/mcp";

    /**
     * 显式指定 MCP 协议版本。
     * 服务端基于 2025-06-18 实现，这里默认走兼容性最好的 2025-11-25 legacy 流程；
     * 留空则交给客户端自动探测。
     */
    private String protocolVersion = "2025-11-25";

    /** 初始化、工具调用、资源读取、提示词获取的默认超时时间。 */
    private Duration timeout = Duration.ofSeconds(30);

}
