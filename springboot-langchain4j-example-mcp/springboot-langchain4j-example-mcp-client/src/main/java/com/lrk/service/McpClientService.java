package com.lrk.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lrk.config.McpClientProp;
import com.lrk.dto.McpViews.PromptArgument;
import com.lrk.dto.McpViews.PromptInfo;
import com.lrk.dto.McpViews.PromptMessage;
import com.lrk.dto.McpViews.PromptResult;
import com.lrk.dto.McpViews.ResourceContent;
import com.lrk.dto.McpViews.ResourceInfo;
import com.lrk.dto.McpViews.ServerStatus;
import com.lrk.dto.McpViews.ToolCallResult;
import com.lrk.dto.McpViews.ToolInfo;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.McpGetPromptResult;
import dev.langchain4j.mcp.client.McpReadResourceResult;
import dev.langchain4j.mcp.client.McpTextContent;
import dev.langchain4j.mcp.client.McpTextResourceContents;
import dev.langchain4j.service.tool.ToolExecutionResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 对 McpClient 的薄封装：把协议对象转换成 controller 易于返回的视图对象。
 * 这里覆盖 MCP 最常用的四类调用：工具、资源、提示词和健康检查。
 */
@Service
public class McpClientService {

    @Resource
    private McpClient mcpClient;
    @Resource
    private McpClientProp properties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * tools/list：列出服务端声明的全部工具。
     */
    public List<ToolInfo> listTools() {
        return mcpClient.listTools().stream()
                .map(spe -> {
                    Map<String, Object> parameters = Map.of();
                    try {
                        JsonNode root = objectMapper.readTree(spe.toJson());
                        JsonNode schema = root.get("parameters");
                        if (schema != null) {
                            parameters = objectMapper.convertValue(schema, new TypeReference<Map<String, Object>>() {
                            });
                        }
                    } catch (JsonProcessingException e) {
                        parameters = Map.of("error", "参数 schema 解析失败：" + e.getOriginalMessage());
                    }
                    return new ToolInfo(spe.name(), spe.description(), parameters);
                })
                .toList();
    }

    /**
     * tools/call：按工具名和参数调用服务端工具。
     */
    public ToolCallResult callTool(String toolName, Map<String, Object> arguments) {
        String argumentsJson;
        try {
            argumentsJson = objectMapper.writeValueAsString(arguments == null ? Map.of() : arguments);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("工具参数无法序列化为 JSON：" + e.getOriginalMessage(), e);
        }

        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name(toolName)
                .arguments(argumentsJson)
                .build();

        ToolExecutionResult result = mcpClient.executeTool(request);
        return new ToolCallResult(toolName, result.isError(), result.resultText());
    }

    /**
     * resources/list：列出服务端提供的只读资源。
     */
    public List<ResourceInfo> listResources() {
        return mcpClient.listResources().stream()
                .map(resource -> new ResourceInfo(resource.uri(), resource.name(), resource.description(), resource.mimeType()))
                .toList();
    }

    /**
     * resources/read：读取指定 URI 的资源内容。
     */
    public List<ResourceContent> readResource(String uri) {
        McpReadResourceResult result = mcpClient.readResource(uri);
        return result.contents().stream()
                .filter(McpTextResourceContents.class::isInstance)
                .map(McpTextResourceContents.class::cast)
                .map(content -> new ResourceContent(content.uri(), content.mimeType(), content.text()))
                .toList();
    }

    /**
     * prompts/list：列出服务端维护的提示词模板。
     */
    public List<PromptInfo> listPrompts() {
        return mcpClient.listPrompts().stream()
                .map(prompt -> new PromptInfo(prompt.name(), prompt.description(), prompt.arguments().stream()
                        .map(argument -> new PromptArgument(argument.name(), argument.description(), argument.required()))
                        .toList()))
                .toList();
    }

    /**
     * prompts/get：按名称和参数渲染提示词模板。
     */
    public PromptResult getPrompt(String name, Map<String, Object> arguments) {
        McpGetPromptResult result = mcpClient.getPrompt(name, arguments == null ? Map.of() : arguments);
        List<PromptMessage> messages = result.messages().stream()
                .map(message -> new PromptMessage(
                        message.role().name().toLowerCase(Locale.ROOT),
                        message.content() instanceof McpTextContent text ? text.text() : "[非文本内容]"))
                .toList();
        return new PromptResult(name, result.description(), messages);
    }

    /**
     * 初始化一次 ping，确认服务端可达。
     */
    public ServerStatus health() {
        mcpClient.checkHealth();
        return new ServerStatus(properties.getUrl(), "UP");
    }

    /**
     * tools/list：列出服务端声明的全部工具。
     * MCP 的 ToolSpecification 没有参数定义，这里尝试解析 JSON 字符串获取参数定义。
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
        } catch (JsonProcessingException e) {
            parameters = Map.of("error", "参数 schema 解析失败：" + e.getOriginalMessage());
        }
        return new ToolInfo(specification.name(), specification.description(), parameters);
    }

}
