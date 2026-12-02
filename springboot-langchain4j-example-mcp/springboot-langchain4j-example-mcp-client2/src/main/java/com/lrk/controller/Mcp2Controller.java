package com.lrk.controller;

import com.lrk.config.ExternalMcpProps;
import com.lrk.dto.Mcp2Views.ServerInfo;
import com.lrk.dto.Mcp2Views.ServerStatus;
import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;
import com.lrk.dto.Mcp2Views.TransportInfo;
import com.lrk.service.McpGateway;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 外部 MCP 服务调用入口。两种传输共用一套路径，只是 {transport} 不同：
 *
 * <pre>
 * GET  /mcp2/info                              当前配置与可用传输
 * GET  /mcp2/{transport}/health                ping 外部服务
 * GET  /mcp2/{transport}/tools                 工具清单
 * POST /mcp2/{transport}/tools/{toolName}      调用工具，body 为参数 JSON
 * GET  /mcp2/{transport}/resources             资源清单
 * GET  /mcp2/{transport}/prompts               提示词清单
 * </pre>
 *
 * {transport} 取值：streamable-http（或 streamable）、sse。
 */
@RestController
@RequestMapping("/mcp2")
public class Mcp2Controller {

    @Resource
    private ExternalMcpProps props;

    private final Map<String, McpGateway> gateways = new LinkedHashMap<>();

    public Mcp2Controller(List<McpGateway> gatewayList) {
        for (McpGateway gateway : gatewayList) {
            gateways.put(gateway.transport(), gateway);
        }
    }

    @GetMapping("/info")
    public ServerInfo info() {
        List<TransportInfo> transports = gateways.values().stream()
                .map(gateway -> new TransportInfo(gateway.transport(), gateway.url()))
                .toList();
        return new ServerInfo(props.getServerName(), props.getProtocolVersion(), transports);
    }

    @GetMapping("/{transport}/health")
    public ServerStatus health(@PathVariable String transport) {
        return gateway(transport).health();
    }

    @GetMapping("/{transport}/tools")
    public List<ToolInfo> listTools(@PathVariable String transport) {
        return gateway(transport).listTools();
    }

    @PostMapping("/{transport}/tools/{toolName}")
    public ToolCallResult callTool(@PathVariable String transport,
                                   @PathVariable String toolName,
                                   @RequestBody(required = false) Map<String, Object> arguments) {
        return gateway(transport).callTool(toolName, arguments);
    }

    @GetMapping("/{transport}/resources")
    public Object listResources(@PathVariable String transport) {
        return gateway(transport).listResources();
    }

    @GetMapping("/{transport}/prompts")
    public Object listPrompts(@PathVariable String transport) {
        return gateway(transport).listPrompts();
    }

    private McpGateway gateway(String transport) {
        McpGateway gateway = gateways.get(transport);
        if (gateway != null) {
            return gateway;
        }
        // 允许 /streamable 这样的简写
        if ("streamable".equalsIgnoreCase(transport)) {
            return gateways.get("streamable-http");
        }
        throw new IllegalArgumentException("不支持的传输方式：" + transport + "，可选：" + gateways.keySet());
    }
}
