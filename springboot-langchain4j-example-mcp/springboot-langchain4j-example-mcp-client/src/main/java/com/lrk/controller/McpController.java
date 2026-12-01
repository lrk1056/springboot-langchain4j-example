package com.lrk.controller;

import com.lrk.dto.McpViews.PromptInfo;
import com.lrk.dto.McpViews.PromptResult;
import com.lrk.dto.McpViews.ResourceContent;
import com.lrk.dto.McpViews.ResourceInfo;
import com.lrk.dto.McpViews.ServerStatus;
import com.lrk.dto.McpViews.ToolCallResult;
import com.lrk.dto.McpViews.ToolInfo;
import com.lrk.service.McpAssistantService;
import com.lrk.service.McpClientService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * MCP 客户端调用示例入口。
 *
 * <pre>
 * GET  /mcp/health                          ping 服务端
 * GET  /mcp/tools                           工具清单
 * POST /mcp/tools/{toolName}                调用工具，body 为参数 JSON
 * GET  /mcp/resources                       资源清单
 * GET  /mcp/resources/read?uri=...          读取资源
 * GET  /mcp/prompts                         提示词清单
 * POST /mcp/prompts/{name}                  渲染提示词，body 为参数 JSON
 * GET  /mcp/chat?message=...                模型自动选择并调用 MCP 工具
 * </pre>
 */
@RestController
@RequestMapping("/mcp")
public class McpController {

    @Resource
    private McpClientService mcpClientService;
    @Resource
    private McpAssistantService mcpAssistantService;

    @GetMapping("/health")
    public ServerStatus health() {
        return mcpClientService.health();
    }

    @GetMapping("/tools")
    public List<ToolInfo> listTools() {
        return mcpClientService.listTools();
    }

    @PostMapping("/tools/{toolName}")
    public ToolCallResult callTool(@PathVariable String toolName, @RequestBody(required = false) Map<String, Object> arguments) {
        return mcpClientService.callTool(toolName, arguments);
    }

    @GetMapping("/resources")
    public List<ResourceInfo> listResources() {
        return mcpClientService.listResources();
    }

    @GetMapping("/resources/read")
    public List<ResourceContent> readResource(@RequestParam String uri) {
        return mcpClientService.readResource(uri);
    }

    @GetMapping("/prompts")
    public List<PromptInfo> listPrompts() {
        return mcpClientService.listPrompts();
    }

    @PostMapping("/prompts/{name}")
    public PromptResult getPrompt(@PathVariable String name, @RequestBody(required = false) Map<String, Object> arguments) {
        return mcpClientService.getPrompt(name, arguments);
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(value = "message", defaultValue = "北京今天天气怎么样？") String message) {
        return mcpAssistantService.chat(message);
    }
}
