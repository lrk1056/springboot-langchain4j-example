package com.lrk.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 只负责绑定外部 MCP 连接配置；客户端本身在 {@code McpGateway} 实现里按需创建。
 */
@Configuration
@EnableConfigurationProperties(ExternalMcpProps.class)
public class ExternalMcpConfig {
}
