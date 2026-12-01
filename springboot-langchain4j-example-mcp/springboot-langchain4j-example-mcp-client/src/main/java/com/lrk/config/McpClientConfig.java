package com.lrk.config;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import dev.langchain4j.service.tool.ToolProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * MCP 客户端配置。
 *
 * <p>三个关键角色：</p>
 * <ol>
 *   <li>{@link StreamableHttpMcpTransport}：负责 MCP Streamable HTTP 协议收发；</li>
 *   <li>{@link McpClient}：负责 initialize、tools/list、tools/call、resources、prompts 等语义；</li>
 *   <li>{@link ToolProvider}：把 MCP 工具接入 LangChain4j AiService，让模型自动选择和调用工具。</li>
 * </ol>
 */
@Configuration
@EnableConfigurationProperties(McpClientProp.class)
public class McpClientConfig {

    /**
     * MCP 客户端在应用启动时完成 initialize（拉取服务端能力），
     * 因此请先启动 mcp-server，再启动本客户端。
     */
    @Bean(destroyMethod = "close")
    public McpClient mcpClient(McpClientProp prop) {
        StreamableHttpMcpTransport transport = StreamableHttpMcpTransport.builder()
                .url(prop.getUrl())
                .timeout(prop.getTimeout())
                .logRequests(true)
                .logResponses(true)
                .build();

        DefaultMcpClient.Builder builder = DefaultMcpClient.builder()
                .transport(transport)
                .key("weather-mcp-server")
                .clientName("springboot-langchain4j-example-mcp-client")
                .clientVersion("1.0.0")
                .initializationTimeout(prop.getTimeout())
                .toolExecutionTimeout(prop.getTimeout())
                .resourcesTimeout(prop.getTimeout())
                .promptsTimeout(prop.getTimeout());

        if (StringUtils.hasText(prop.getProtocolVersion())) {
            builder.protocolVersion(prop.getProtocolVersion());
        }

        return builder.build();
    }

    @Bean
    public ToolProvider mcpToolProvider(McpClient mcpClient) {
        return McpToolProvider.builder()
                .mcpClients(mcpClient)
//                .filterToolNames()    // 过滤只需要的工具
                .build();
    }
}
