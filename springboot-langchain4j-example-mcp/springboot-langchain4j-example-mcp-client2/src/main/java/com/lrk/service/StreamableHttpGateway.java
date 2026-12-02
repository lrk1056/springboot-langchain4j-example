package com.lrk.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lrk.config.ExternalMcpProps;
import com.lrk.dto.Mcp2Views.PromptArgument;
import com.lrk.dto.Mcp2Views.PromptInfo;
import com.lrk.dto.Mcp2Views.ResourceInfo;
import com.lrk.dto.Mcp2Views.ServerStatus;
import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import dev.langchain4j.service.tool.ToolExecutionResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * Streamable HTTP 分支：完全使用 LangChain4j 自带的 MCP 客户端。
 *
 * <p>{@link StreamableHttpMcpTransport} 负责协议收发，{@link DefaultMcpClient}
 * 负责 initialize / tools / resources / prompts 的语义。客户端在第一次调用时创建，
 * 避免外部服务不可达时连应用都起不来。</p>
 */
@Service
public class StreamableHttpGateway implements McpGateway {

    public static final String TRANSPORT = "streamable-http";

    @Resource
    private ExternalMcpProps props;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Object lock = new Object();

    private volatile McpClient client;

    @Override
    public String transport() {
        return TRANSPORT;
    }

    @Override
    public String url() {
        return props.getStreamableUrl();
    }

    /**
     * 供聊天服务复用同一个连接，避免重复初始化。
     */
    public McpClient mcpClient() {
        McpClient current = client;
        if (current != null) {
            return current;
        }
        synchronized (lock) {
            if (client != null) {
                return client;
            }
            try {
                StreamableHttpMcpTransport.Builder transportBuilder = StreamableHttpMcpTransport.builder()
                        .url(props.getStreamableUrl())
                        .timeout(props.getTimeout())
                        .logRequests(true)
                        .logResponses(true);
                if (StringUtils.hasText(props.getToken())) {
                    transportBuilder.customHeaders(Map.of("Authorization", "Bearer " + props.getToken()));
                }

                DefaultMcpClient.Builder builder = DefaultMcpClient.builder()
                        .transport(transportBuilder.build())
                        .key("external-" + props.getServerName())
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
                throw new ExternalMcpException(TRANSPORT, props.getStreamableUrl(),
                        "连接外部 MCP 服务失败：" + e.getMessage(), e);
            }
        }
    }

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
        return new ServerStatus(TRANSPORT, props.getStreamableUrl(), "UP");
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
