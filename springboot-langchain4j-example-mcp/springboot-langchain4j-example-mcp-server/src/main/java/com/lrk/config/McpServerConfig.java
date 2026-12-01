package com.lrk.config;

import com.lrk.prompt.AssistantPrompt;
import com.lrk.resource.AppResource;
import com.lrk.tool.CalculatorTool;
import com.lrk.tool.OrderTool;
import com.lrk.tool.TimeTool;
import com.lrk.tool.WeatherTool;
import dev.langchain4j.community.mcp.server.McpServer;
import dev.langchain4j.community.mcp.server.transport.McpHttpHandler;
import dev.langchain4j.mcp.protocol.McpImplementation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 组装 MCP 服务端：把 Spring 容器里的 @Tool bean、@Resource bean、@Prompt bean 注册到同一个 McpServer。
 *
 * <p>这里直接使用 langchain4j-community-mcp-server 的 {@link McpServer}，
 * 再由 {@link com.lrk.controller.McpController} 把 {@link McpHttpHandler}
 * 挂到 Spring MVC 的 {@code /mcp} 上，实现无状态 Streamable HTTP 传输。</p>
 */
@Configuration
public class McpServerConfig {

    @Value("${mcp.server.name}")
    private String serverName;
    @Value("${mcp.server.version}")
    private String serverVersion;

    @Bean
    public McpServer mcpServer(WeatherTool weatherTool, CalculatorTool calculatorTool, TimeTool timeTool, OrderTool orderTool, AppResource appResource, AssistantPrompt assistantPrompt) {
        return McpServer.builder()
                .tools(List.of(weatherTool, calculatorTool, timeTool, orderTool))   // 注册工具
                .resources(List.of(appResource))   // 注册资源
                .prompts(List.of(assistantPrompt))   // 注册提示词
                .serverInfo(new McpImplementation(serverName, serverVersion))   // MCP 服务端信息
                .build();
    }

    @Bean
    public McpHttpHandler mcpHttpHandler(McpServer mcpServer) {
        // 默认拒绝携带 Origin 的浏览器请求，符合 MCP 规范对 DNS rebinding 的防护要求；
        // curl、LangChain4j MCP 客户端等非浏览器客户端不会携带 Origin。
        return new McpHttpHandler(mcpServer);
    }

}
