package com.lrk.resource;

import dev.langchain4j.community.mcp.server.Resource;
import org.springframework.stereotype.Component;

/**
 * MCP 资源示例：资源是只读数据，客户端通过 resources/list 和 resources/read 获取。
 */
@Component
public class AppResource {

    @Resource(
            uri = "config://app/info",
            name = "应用信息",
            description = "MCP 服务端应用的基本信息与对外能力清单",
            mimeType = "application/json")
    public String appInfo() {
        return """
                {
                  "name": "springboot-langchain4j-example-mcp-server",
                  "version": "1.0.0",
                  "transport": "streamable-http",
                  "endpoint": "/mcp",
                  "capabilities": ["tools", "resources", "prompts"],
                  "tools": ["getWeather", "add", "subtract", "multiply", "divide", "currentDateTime", "queryOrder"]
                }
                """;
    }

    @Resource(
            uri = "weather://cities",
            name = "支持天气查询的城市",
            description = "天气工具当前支持的城市列表",
            mimeType = "text/plain")
    public String supportedCities() {
        return "北京、上海、成都、广州、深圳、杭州";
    }

    @Resource(
            uri = "docs://mcp/usage",
            name = "MCP 调用说明",
            description = "如何在客户端调用本服务的工具、资源和提示词",
            mimeType = "text/markdown")
    public String usage() {
        return """
                # MCP 服务调用说明

                - 端点：POST http://localhost:8080/mcp
                - 协议：MCP Streamable HTTP（无状态，每条 JSON-RPC 请求独立响应）

                ## 工具
                1. `tools/list` 获取工具清单。
                2. `tools/call` 传入工具名和参数，例如：
                   ```json
                   {"city": "北京"}
                   ```

                ## 资源
                使用 `resources/read` 读取 `config://app/info`、`weather://cities`、`docs://mcp/usage`。

                ## 提示词
                使用 `prompts/get` 获取 `weather-report`、`order-followup` 提示词模板。
                """;
    }
}
