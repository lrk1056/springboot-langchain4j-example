package com.lrk.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lrk.dto.Mcp2Views.PromptArgument;
import com.lrk.dto.Mcp2Views.PromptInfo;
import com.lrk.dto.Mcp2Views.ResourceInfo;
import com.lrk.dto.Mcp2Views.ServerStatus;
import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.service.tool.ToolExecutionResult;

import java.util.List;
import java.util.Map;

/**
 * LangChain4j 客户端的公共实现：协议语义都走 {@link McpClient}，
 * 子类只决定用哪种传输、连到哪个地址。
 *
 * <p>目前有两个子类：streamable HTTP 与 stdio。SSE 分支不在这里，
 * 因为 LangChain4j 1.19 之后已经删掉了 HTTP+SSE 传输，那条链路改用官方 MCP SDK。</p>
 */
public abstract class Langchain4jMacGatewaySupport implements McpGateway {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 由子类提供已建好的客户端，实现里负责缓存与懒加载。 */
    protected abstract McpClient mcpClient();

    @Override
    public List<ToolInfo> listTools() {
        return mcpClient().listTools().stream().map(this::toToolInfo).toList();
    }

    @Override
    public ToolCallResult callTool(String toolName, Map<String, Object> arguments) {
        String argumentsJson;
        try {
            argumentsJson = objectMapper.writeValueAsString(arguments == null ? Map.of() : arguments);
        } catch (Exception e) {
            throw new IllegalArgumentException("工具参数无法序列化为 JSON：" + e.getMessage(), e);
        }

        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name(toolName)
                .arguments(argumentsJson)
                .build();

        ToolExecutionResult result = mcpClient().executeTool(request);
        return new ToolCallResult(toolName, result.isError(), result.resultText());
    }

    @Override
    public List<ResourceInfo> listResources() {
        return mcpClient().listResources().stream()
                .map(resource -> new ResourceInfo(resource.uri(), resource.name(), resource.description(), resource.mimeType()))
                .toList();
    }

    @Override
    public List<PromptInfo> listPrompts() {
        return mcpClient().listPrompts().stream()
                .map(prompt -> new PromptInfo(prompt.name(), prompt.description(), prompt.arguments().stream()
                        .map(argument -> new PromptArgument(argument.name(), argument.description(), argument.required()))
                        .toList()))
                .toList();
    }

    @Override
    public ServerStatus health() {
        mcpClient().checkHealth();
        return new ServerStatus(transport(), url(), "UP");
    }

    /**
     * MCP 的 ToolSpecification 不直接暴露参数定义，这里从它的 JSON 表示里取 parameters。
     */
    private ToolInfo toToolInfo(ToolSpecification specification) {
        Map<String, Object> parameters = Map.of();
        try {
            JsonNode root = objectMapper.readTree(specification.toJson());
            JsonNode schema = root.get("parameters");
            if (schema != null) {
                parameters = objectMapper.convertValue(schema, new TypeReference<Map<String, Object>>() {
                });
            }
        } catch (Exception e) {
            parameters = Map.of("error", "参数 schema 解析失败：" + e.getMessage());
        }
        return new ToolInfo(specification.name(), specification.description(), parameters);
    }
}
